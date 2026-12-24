package com.nerdysoft.issuer.gateway.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.nerdysoft.issuer.gateway.client.AuthorizationClient;
import com.nerdysoft.issuer.gateway.client.HsmClient;
import com.nerdysoft.issuer.gateway.client.TokenVaultClient;
import com.nerdysoft.issuer.gateway.dto.AuthorizationRequestDto;
import com.nerdysoft.issuer.gateway.exception.DependencyUnavailableException;
import com.nerdysoft.issuer.gateway.mapper.AuthorizationMapper;
import com.nerdysoft.issuer.gateway.model.CardTransaction;
import com.nerdysoft.issuer.gateway.model.CheckResult;
import com.nerdysoft.issuer.gateway.model.GatewayResponse;
import com.nerdysoft.issuer.gateway.model.PanToken;
import com.nerdysoft.issuer.gateway.model.TransactionKey;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class GatewayServiceImplTest {

    private static final String PAN = "4111111111111111";
    private static final PanToken TOKEN = new PanToken(UUID.randomUUID(), "411111******1111");

    private final TokenVaultClient vault = mock(TokenVaultClient.class);
    private final HsmClient hsm = mock(HsmClient.class);
    private final AuthorizationClient authorization = mock(AuthorizationClient.class);
    private final GatewayServiceImpl service = new GatewayServiceImpl(vault, hsm, authorization,
            new AuthorizationMapper());

    @Test
    void sendsTokenAndCvvResultButNeverThePan() {
        when(vault.tokenize(PAN)).thenReturn(Optional.of(TOKEN));
        when(hsm.verifyCvv(PAN, "2812", "123")).thenReturn(CheckResult.PASS);
        when(authorization.authorize(any())).thenReturn(new GatewayResponse("00", "123456", UUID.randomUUID()));

        GatewayResponse response = service.authorize(transaction("123"));

        ArgumentCaptor<AuthorizationRequestDto> sent = ArgumentCaptor.forClass(AuthorizationRequestDto.class);
        verify(authorization).authorize(sent.capture());
        assertThat(response.responseCode()).isEqualTo("00");
        assertThat(sent.getValue().panToken()).isEqualTo(TOKEN.token());
        assertThat(sent.getValue().cvv()).isEqualTo(CheckResult.PASS);
        assertThat(sent.getValue().channel()).isEqualTo("ECOM");
        assertThat(sent.getValue().toString()).doesNotContain(PAN);
    }

    @Test
    void missingCvvIsNotPresentAndSkipsHsm() {
        when(vault.tokenize(PAN)).thenReturn(Optional.of(TOKEN));
        when(authorization.authorize(any())).thenReturn(new GatewayResponse("00", "123456", UUID.randomUUID()));

        service.authorize(transaction(null));

        verifyNoInteractions(hsm);
    }

    @Test
    void unknownCardIsDeclinedWithoutAskingIssuer() {
        when(vault.tokenize(PAN)).thenReturn(Optional.empty());

        assertThat(service.authorize(transaction("123")).responseCode()).isEqualTo("14");
        verifyNoInteractions(hsm, authorization);
    }

    @Test
    void issuerTimeoutAnswers91AndSendsReversal() {
        when(vault.tokenize(PAN)).thenReturn(Optional.of(TOKEN));
        when(hsm.verifyCvv(any(), any(), any())).thenReturn(CheckResult.PASS);
        when(authorization.authorize(any()))
                .thenThrow(new DependencyUnavailableException("authorization-service", null));
        CardTransaction transaction = transaction("123");

        assertThat(service.authorize(transaction).responseCode()).isEqualTo("91");
        verify(authorization).reverse(transaction.key());
    }

    private static CardTransaction transaction(String cvv2) {
        return new CardTransaction("0100", "000000", PAN, "2812", cvv2, 2_500, "980",
                new TransactionKey("400001", "000123", Instant.parse("2026-12-24T10:00:00Z")), "123456789012",
                "T0000001", "M00000000000001", "Silpo", "5411", "804", "010");
    }
}
