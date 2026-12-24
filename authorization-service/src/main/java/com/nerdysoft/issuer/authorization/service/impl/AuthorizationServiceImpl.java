package com.nerdysoft.issuer.authorization.service.impl;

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
import com.nerdysoft.issuer.authorization.model.SecurityChecks;
import com.nerdysoft.issuer.authorization.model.TransactionKey;
import com.nerdysoft.issuer.authorization.repository.AuthorizationRepository;
import com.nerdysoft.issuer.authorization.service.ApprovalCodeGenerator;
import com.nerdysoft.issuer.authorization.service.AuthorizationService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthorizationServiceImpl implements AuthorizationService {

    private static final int REVERSAL_ATTEMPTS = 3;

    private final AuthorizationRepository repository;
    private final CardClient cards;
    private final FincrimeClient fincrime;
    private final LedgerClient ledger;
    private final ApprovalCodeGenerator approvalCodes;

    @Override
    public AuthorizationResult authorize(AuthorizationRequest request) {
        Optional<Authorization> existing = repository.findByKey(request.key());
        if (existing.isPresent()) {
            log.info("Repeated authorization {} answered from storage", existing.get().getId());
            return AuthorizationResult.of(existing.get());
        }
        Authorization authorization = Authorization.start(request);
        try {
            repository.insert(authorization);
        } catch (DuplicateKeyException e) {
            return AuthorizationResult.of(repository.findByKey(request.key()).orElseThrow());
        }
        try {
            decide(authorization);
        } catch (DependencyUnavailableException e) {
            log.warn("Authorization {} declined: {}", authorization.getId(), e.getMessage());
            authorization.decline(ResponseCode.ISSUER_UNAVAILABLE, e.getMessage());
        }
        if (!repository.update(authorization)) {
            Authorization current = repository.findById(authorization.getId()).orElseThrow();
            log.warn("Authorization {} changed while deciding, now {}", current.getId(), current.getStatus());
            if (authorization.getStatus() == AuthorizationStatus.APPROVED && !current.holdsMoney()) {
                releaseQuietly(authorization);
            }
            return AuthorizationResult.of(current);
        }
        log.info("Authorization {} {} {} amount {} {} at {}", authorization.getId(), authorization.getStatus(),
                authorization.getResponseCode().getCode(), request.amount(), request.currency(),
                request.merchant().merchantName());
        return AuthorizationResult.of(authorization);
    }

    @Override
    public AuthorizationResult reverse(TransactionKey original) {
        for (int attempt = 0; attempt < REVERSAL_ATTEMPTS; attempt++) {
            Optional<Authorization> found = repository.findByKey(original);
            if (found.isEmpty()) {
                return new AuthorizationResult(null, null, ResponseCode.NO_ORIGINAL, null, null);
            }
            Authorization authorization = found.get();
            if (!authorization.holdsMoney()) {
                return reversed(authorization);
            }
            ledger.release(authorization.getId());
            authorization.reverse();
            if (repository.update(authorization)) {
                log.info("Authorization {} reversed", authorization.getId());
                return reversed(authorization);
            }
        }
        throw new IllegalStateException("Authorization " + original + " keeps changing, reversal not stored");
    }

    private void decide(Authorization authorization) {
        AuthorizationRequest request = authorization.getRequest();
        Optional<ResponseCode> security = securityDecline(request.securityChecks());
        if (security.isPresent()) {
            authorization.decline(security.get(), "SECURITY_CHECK_FAILED");
            return;
        }
        CardCheck card = cards.check(request);
        authorization.attachCard(card.cardId(), card.accountId());
        if (card.outcome() != CardOutcome.APPROVED) {
            authorization.decline(cardDecline(card.outcome()), card.outcome().name());
            return;
        }
        if (fincrime.screen(authorization) == FraudVerdict.BLOCK) {
            authorization.decline(ResponseCode.SUSPECTED_FRAUD, "FRAUD_SCREENING");
            return;
        }
        HoldOutcome hold;
        try {
            hold = ledger.reserve(authorization);
        } catch (DependencyUnavailableException e) {
            releaseQuietly(authorization);
            throw e;
        }
        if (hold == HoldOutcome.RESERVED) {
            authorization.approve(approvalCodes.next());
        } else {
            authorization.decline(holdDecline(hold), hold.name());
        }
    }

    private Optional<ResponseCode> securityDecline(SecurityChecks checks) {
        if (checks.anyUnavailable()) {
            return Optional.of(ResponseCode.ISSUER_UNAVAILABLE);
        }
        if (checks.cvv() == CheckResult.FAIL) {
            return Optional.of(ResponseCode.CVV_FAILED);
        }
        if (checks.pin() == CheckResult.FAIL) {
            return Optional.of(ResponseCode.INCORRECT_PIN);
        }
        if (checks.arqc() == CheckResult.FAIL) {
            return Optional.of(ResponseCode.DO_NOT_HONOR);
        }
        return Optional.empty();
    }

    private ResponseCode cardDecline(CardOutcome outcome) {
        return switch (outcome) {
            case CARD_NOT_FOUND -> ResponseCode.INVALID_CARD;
            case CARD_BLOCKED -> ResponseCode.RESTRICTED_CARD;
            case CARD_EXPIRED, EXPIRY_MISMATCH -> ResponseCode.EXPIRED_CARD;
            case LIMIT_EXCEEDED -> ResponseCode.EXCEEDS_LIMIT;
            case APPROVED -> throw new IllegalArgumentException("Approved card is not a decline");
        };
    }

    private ResponseCode holdDecline(HoldOutcome outcome) {
        return switch (outcome) {
            case INSUFFICIENT_FUNDS -> ResponseCode.INSUFFICIENT_FUNDS;
            case ACCOUNT_BLOCKED -> ResponseCode.RESTRICTED_CARD;
            case ACCOUNT_NOT_FOUND -> ResponseCode.INVALID_CARD;
            case CURRENCY_MISMATCH -> ResponseCode.INVALID_TRANSACTION;
            case ALREADY_RELEASED, RELEASED, RESERVED -> ResponseCode.SYSTEM_ERROR;
        };
    }

    private void releaseQuietly(Authorization authorization) {
        try {
            ledger.release(authorization.getId());
        } catch (DependencyUnavailableException e) {
            log.error("Hold of authorization {} not released, it will expire on its own", authorization.getId());
        }
    }

    private AuthorizationResult reversed(Authorization authorization) {
        return new AuthorizationResult(authorization.getId(), authorization.getStatus(), ResponseCode.APPROVED, null,
                null);
    }
}
