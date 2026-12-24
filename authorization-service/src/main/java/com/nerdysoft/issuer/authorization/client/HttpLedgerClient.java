package com.nerdysoft.issuer.authorization.client;

import com.nerdysoft.issuer.authorization.dto.HoldRequestDto;
import com.nerdysoft.issuer.authorization.dto.HoldResponseDto;
import com.nerdysoft.issuer.authorization.exception.DependencyUnavailableException;
import com.nerdysoft.issuer.authorization.model.Authorization;
import com.nerdysoft.issuer.authorization.model.AuthorizationRequest;
import com.nerdysoft.issuer.authorization.model.HoldOutcome;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@RequiredArgsConstructor
public class HttpLedgerClient implements LedgerClient {

    private final RestClient rest;

    @Override
    public HoldOutcome reserve(Authorization authorization) {
        AuthorizationRequest request = authorization.getRequest();
        HoldRequestDto body = new HoldRequestDto(authorization.getId(), authorization.getAccountId(),
                request.amount(), request.currency(), request.merchant().merchantName());
        HoldResponseDto response;
        try {
            response = rest.post().uri("/internal/v1/holds")
                    .body(body).retrieve().body(HoldResponseDto.class);
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("ledger-service", e);
        }
        if (response == null) {
            throw new DependencyUnavailableException("ledger-service", null);
        }
        return response.outcome();
    }

    @Override
    public void release(UUID authorizationId) {
        try {
            rest.post().uri("/internal/v1/holds/{authorizationId}/release", authorizationId).retrieve().toBodilessEntity();
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("ledger-service", e);
        }
    }
}
