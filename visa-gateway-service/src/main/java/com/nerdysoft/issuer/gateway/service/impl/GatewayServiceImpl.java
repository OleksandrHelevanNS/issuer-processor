package com.nerdysoft.issuer.gateway.service.impl;

import com.nerdysoft.issuer.gateway.client.AuthorizationClient;
import com.nerdysoft.issuer.gateway.client.HsmClient;
import com.nerdysoft.issuer.gateway.client.TokenVaultClient;
import com.nerdysoft.issuer.gateway.exception.DependencyUnavailableException;
import com.nerdysoft.issuer.gateway.mapper.AuthorizationMapper;
import com.nerdysoft.issuer.gateway.model.CardTransaction;
import com.nerdysoft.issuer.gateway.model.CheckResult;
import com.nerdysoft.issuer.gateway.model.GatewayResponse;
import com.nerdysoft.issuer.gateway.model.PanToken;
import com.nerdysoft.issuer.gateway.model.TransactionKey;
import com.nerdysoft.issuer.gateway.service.GatewayService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class GatewayServiceImpl implements GatewayService {

    private final TokenVaultClient vault;
    private final HsmClient hsm;
    private final AuthorizationClient authorization;
    private final AuthorizationMapper mapper;

    @Override
    public GatewayResponse authorize(CardTransaction transaction) {
        Optional<PanToken> token;
        try {
            token = vault.tokenize(transaction.pan());
        } catch (DependencyUnavailableException e) {
            log.warn("{} not sent: {}", transaction, e.getMessage());
            return GatewayResponse.of(GatewayResponse.ISSUER_UNAVAILABLE);
        }
        if (token.isEmpty()) {
            log.info("{} declined: card is not issued by us", transaction);
            return GatewayResponse.of(GatewayResponse.INVALID_CARD);
        }
        CheckResult cvv = transaction.cvv2() == null || transaction.cvv2().isBlank()
                ? CheckResult.NOT_PRESENT
                : hsm.verifyCvv(transaction.pan(), transaction.expiry(), transaction.cvv2());
        try {
            GatewayResponse response = authorization.authorize(mapper.toRequest(transaction, token.get(), cvv));
            log.info("{} answered {} {}", transaction, response.responseCode(), response.authorizationId());
            return response;
        } catch (DependencyUnavailableException e) {
            log.warn("{} timed out, sending reversal", transaction);
            reverseQuietly(transaction.key());
            return GatewayResponse.of(GatewayResponse.ISSUER_UNAVAILABLE);
        }
    }

    @Override
    public GatewayResponse reverse(TransactionKey original) {
        try {
            GatewayResponse response = authorization.reverse(original);
            log.info("Reversal of stan {} answered {}", original.stan(), response.responseCode());
            return response;
        } catch (DependencyUnavailableException e) {
            log.warn("Reversal of stan {} not delivered: {}", original.stan(), e.getMessage());
            return GatewayResponse.of(GatewayResponse.ISSUER_UNAVAILABLE);
        }
    }

    private void reverseQuietly(TransactionKey key) {
        try {
            authorization.reverse(key);
        } catch (DependencyUnavailableException e) {
            log.error("Timeout reversal of stan {} not delivered", key.stan());
        }
    }
}
