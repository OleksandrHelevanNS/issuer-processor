package com.nerdysoft.issuer.gateway.mapper;

import com.nerdysoft.issuer.gateway.config.ServicesProperties;
import com.nerdysoft.issuer.gateway.dto.CardAuthorizationRequest;
import com.nerdysoft.issuer.gateway.dto.CardAuthorizationResponse;
import com.nerdysoft.issuer.gateway.dto.CardReversalRequest;
import com.nerdysoft.issuer.gateway.model.CardTransaction;
import com.nerdysoft.issuer.gateway.model.GatewayResponse;
import com.nerdysoft.issuer.gateway.model.TransactionKey;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CardRequestMapper {

    private final ServicesProperties properties;
    private final Clock clock;
    private final SecureRandom random;

    public CardTransaction toTransaction(CardAuthorizationRequest request) {
        TransactionKey key = new TransactionKey(properties.acquirerId(), "%06d".formatted(random.nextInt(1_000_000)),
                clock.instant().truncatedTo(ChronoUnit.SECONDS));
        return new CardTransaction("0100", "000000", request.pan(), request.expiry(), request.cvv2(),
                request.amount(), orDefault(request.currency(), "980"), key,
                "%012d".formatted(random.nextLong(1_000_000_000_000L)), "T0000001", "M00000000000001",
                orDefault(request.merchantName(), "Demo Shop"), orDefault(request.mcc(), "5411"),
                orDefault(request.country(), "804"), orDefault(request.posEntryMode(), "010"));
    }

    public TransactionKey toKey(CardReversalRequest request) {
        return new TransactionKey(request.acquirerId(), request.stan(), request.transmittedAt());
    }

    public CardAuthorizationResponse toResponse(GatewayResponse response, TransactionKey key) {
        return new CardAuthorizationResponse(response.authorizationId(), response.responseCode(),
                response.approvalCode(), key.acquirerId(), key.stan(), key.transmittedAt());
    }

    private String orDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
