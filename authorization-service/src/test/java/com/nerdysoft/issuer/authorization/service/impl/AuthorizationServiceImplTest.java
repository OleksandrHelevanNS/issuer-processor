package com.nerdysoft.issuer.authorization.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.nerdysoft.issuer.authorization.TestData;
import com.nerdysoft.issuer.authorization.client.CardClient;
import com.nerdysoft.issuer.authorization.client.FincrimeClient;
import com.nerdysoft.issuer.authorization.client.LedgerClient;
import com.nerdysoft.issuer.authorization.exception.DependencyUnavailableException;
import com.nerdysoft.issuer.authorization.model.Authorization;
import com.nerdysoft.issuer.authorization.model.AuthorizationRequest;
import com.nerdysoft.issuer.authorization.model.AuthorizationResult;
import com.nerdysoft.issuer.authorization.model.AuthorizationStatus;
import com.nerdysoft.issuer.authorization.model.CardCheck;
import com.nerdysoft.issuer.authorization.model.CardOutcome;
import com.nerdysoft.issuer.authorization.model.CheckResult;
import com.nerdysoft.issuer.authorization.model.FraudVerdict;
import com.nerdysoft.issuer.authorization.model.HoldOutcome;
import com.nerdysoft.issuer.authorization.model.ResponseCode;
import com.nerdysoft.issuer.authorization.repository.AuthorizationRepository;
import com.nerdysoft.issuer.authorization.service.ApprovalCodeGenerator;
import java.security.SecureRandom;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthorizationServiceImplTest {

    private static final UUID CARD = UUID.randomUUID();
    private static final UUID ACCOUNT = UUID.randomUUID();

    private final AuthorizationRepository repository = mock(AuthorizationRepository.class);
    private final CardClient cards = mock(CardClient.class);
    private final FincrimeClient fincrime = mock(FincrimeClient.class);
    private final LedgerClient ledger = mock(LedgerClient.class);
    private final AuthorizationServiceImpl service = new AuthorizationServiceImpl(repository, cards, fincrime, ledger,
            new ApprovalCodeGenerator(new SecureRandom()));

    @BeforeEach
    void happyPath() {
        when(repository.findByKey(any())).thenReturn(Optional.empty());
        when(repository.update(any())).thenReturn(true);
        when(cards.check(any())).thenReturn(new CardCheck(CardOutcome.APPROVED, CARD, ACCOUNT));
        when(fincrime.screen(any())).thenReturn(FraudVerdict.ALLOW);
        when(ledger.reserve(any())).thenReturn(HoldOutcome.RESERVED);
    }

    @Test
    void approvesAndHoldsMoney() {
        AuthorizationResult result = service.authorize(TestData.request(CheckResult.PASS));

        assertThat(result.responseCode()).isEqualTo(ResponseCode.APPROVED);
        assertThat(result.status()).isEqualTo(AuthorizationStatus.APPROVED);
        assertThat(result.approvalCode()).matches("[0-9]{6}");
        verify(ledger).reserve(any());
        verify(repository).insert(any());
    }

    @Test
    void repeatedRequestIsAnsweredFromStorage() {
        AuthorizationRequest request = TestData.request(CheckResult.PASS);
        Authorization stored = Authorization.start(request);
        stored.approve("123456");
        when(repository.findByKey(request.key())).thenReturn(Optional.of(stored));

        AuthorizationResult result = service.authorize(request);

        assertThat(result.approvalCode()).isEqualTo("123456");
        verifyNoInteractions(cards, fincrime, ledger);
    }

    @Test
    void wrongCvvIsDeclinedBeforeAnyCall() {
        AuthorizationResult result = service.authorize(TestData.request(CheckResult.FAIL));

        assertThat(result.responseCode()).isEqualTo(ResponseCode.CVV_FAILED);
        verifyNoInteractions(cards, fincrime, ledger);
    }

    @Test
    void cardOutcomesBecomeResponseCodes() {
        assertThat(declineFor(CardOutcome.CARD_NOT_FOUND)).isEqualTo(ResponseCode.INVALID_CARD);
        assertThat(declineFor(CardOutcome.CARD_BLOCKED)).isEqualTo(ResponseCode.RESTRICTED_CARD);
        assertThat(declineFor(CardOutcome.CARD_EXPIRED)).isEqualTo(ResponseCode.EXPIRED_CARD);
        assertThat(declineFor(CardOutcome.LIMIT_EXCEEDED)).isEqualTo(ResponseCode.EXCEEDS_LIMIT);
        verifyNoInteractions(fincrime, ledger);
    }

    @Test
    void fraudBlockStopsBeforeLedger() {
        when(fincrime.screen(any())).thenReturn(FraudVerdict.BLOCK);

        AuthorizationResult result = service.authorize(TestData.request(CheckResult.PASS));

        assertThat(result.responseCode()).isEqualTo(ResponseCode.SUSPECTED_FRAUD);
        verifyNoInteractions(ledger);
    }

    @Test
    void insufficientFundsIsDeclined() {
        when(ledger.reserve(any())).thenReturn(HoldOutcome.INSUFFICIENT_FUNDS);

        AuthorizationResult result = service.authorize(TestData.request(CheckResult.PASS));

        assertThat(result.responseCode()).isEqualTo(ResponseCode.INSUFFICIENT_FUNDS);
        assertThat(result.declineReason()).isEqualTo("INSUFFICIENT_FUNDS");
    }

    @Test
    void ledgerTimeoutDeclinesAndReleasesThePossibleHold() {
        when(ledger.reserve(any())).thenThrow(new DependencyUnavailableException("ledger-service", null));

        AuthorizationResult result = service.authorize(TestData.request(CheckResult.PASS));

        assertThat(result.responseCode()).isEqualTo(ResponseCode.ISSUER_UNAVAILABLE);
        verify(ledger).release(result.authorizationId());
    }

    @Test
    void cardServiceDownIsIssuerUnavailable() {
        when(cards.check(any())).thenThrow(new DependencyUnavailableException("card-service", null));

        AuthorizationResult result = service.authorize(TestData.request(CheckResult.PASS));

        assertThat(result.responseCode()).isEqualTo(ResponseCode.ISSUER_UNAVAILABLE);
        verify(ledger, never()).release(any());
    }

    @Test
    void reversalReleasesTheHold() {
        AuthorizationRequest request = TestData.request(CheckResult.PASS);
        Authorization stored = Authorization.start(request);
        stored.approve("123456");
        when(repository.findByKey(request.key())).thenReturn(Optional.of(stored));

        AuthorizationResult result = service.reverse(request.key());

        assertThat(result.responseCode()).isEqualTo(ResponseCode.APPROVED);
        assertThat(result.status()).isEqualTo(AuthorizationStatus.REVERSED);
        verify(ledger).release(stored.getId());
    }

    @Test
    void reversalOfDeclinedAuthorizationTouchesNothing() {
        AuthorizationRequest request = TestData.request(CheckResult.PASS);
        Authorization stored = Authorization.start(request);
        stored.decline(ResponseCode.INSUFFICIENT_FUNDS, "INSUFFICIENT_FUNDS");
        when(repository.findByKey(request.key())).thenReturn(Optional.of(stored));

        assertThat(service.reverse(request.key()).responseCode()).isEqualTo(ResponseCode.APPROVED);
        verifyNoInteractions(ledger);
    }

    @Test
    void reversalWithoutOriginal() {
        assertThat(service.reverse(TestData.request(CheckResult.PASS).key()).responseCode())
                .isEqualTo(ResponseCode.NO_ORIGINAL);
    }

    private ResponseCode declineFor(CardOutcome outcome) {
        when(cards.check(any())).thenReturn(new CardCheck(outcome, CARD, ACCOUNT));
        return service.authorize(TestData.request(CheckResult.PASS)).responseCode();
    }
}
