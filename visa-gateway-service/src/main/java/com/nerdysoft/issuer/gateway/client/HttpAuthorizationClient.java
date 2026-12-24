package com.nerdysoft.issuer.gateway.client;

import com.nerdysoft.issuer.gateway.dto.AuthorizationRequestDto;
import com.nerdysoft.issuer.gateway.dto.AuthorizationResponseDto;
import com.nerdysoft.issuer.gateway.dto.ReversalRequestDto;
import com.nerdysoft.issuer.gateway.exception.DependencyUnavailableException;
import com.nerdysoft.issuer.gateway.model.GatewayResponse;
import com.nerdysoft.issuer.gateway.model.TransactionKey;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@RequiredArgsConstructor
public class HttpAuthorizationClient implements AuthorizationClient {

    private final RestClient rest;

    @Override
    public GatewayResponse authorize(AuthorizationRequestDto request) {
        return post("/internal/v1/authorizations", request);
    }

    @Override
    public GatewayResponse reverse(TransactionKey original) {
        return post("/internal/v1/reversals",
                new ReversalRequestDto(original.acquirerId(), original.stan(), original.transmittedAt()));
    }

    private GatewayResponse post(String uri, Object body) {
        AuthorizationResponseDto response;
        try {
            response = rest.post().uri(uri).body(body).retrieve().body(AuthorizationResponseDto.class);
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("authorization-service", e);
        }
        if (response == null || response.responseCode() == null) {
            throw new DependencyUnavailableException("authorization-service", null);
        }
        return new GatewayResponse(response.responseCode(), response.approvalCode(), response.authorizationId());
    }
}
