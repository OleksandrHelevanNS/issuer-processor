package com.nerdysoft.issuer.authorization.client;

import com.nerdysoft.issuer.authorization.dto.ScreeningRequestDto;
import com.nerdysoft.issuer.authorization.dto.ScreeningResponseDto;
import com.nerdysoft.issuer.authorization.exception.DependencyUnavailableException;
import com.nerdysoft.issuer.authorization.model.Authorization;
import com.nerdysoft.issuer.authorization.model.AuthorizationRequest;
import com.nerdysoft.issuer.authorization.model.FraudVerdict;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@RequiredArgsConstructor
public class HttpFincrimeClient implements FincrimeClient {

    private final RestClient rest;

    @Override
    public FraudVerdict screen(Authorization authorization) {
        AuthorizationRequest request = authorization.getRequest();
        ScreeningRequestDto body = new ScreeningRequestDto(authorization.getId(), authorization.getCardId(),
                request.amount(), request.currency(), request.merchant().mcc(), request.merchant().country());
        ScreeningResponseDto response;
        try {
            response = rest.post().uri("/internal/v1/screenings")
                    .body(body).retrieve().body(ScreeningResponseDto.class);
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("fincrime-service", e);
        }
        if (response == null) {
            throw new DependencyUnavailableException("fincrime-service", null);
        }
        return response.verdict();
    }
}
