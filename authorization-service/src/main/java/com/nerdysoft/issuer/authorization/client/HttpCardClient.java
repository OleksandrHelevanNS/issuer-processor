package com.nerdysoft.issuer.authorization.client;

import com.nerdysoft.issuer.authorization.dto.CardCheckRequestDto;
import com.nerdysoft.issuer.authorization.dto.CardCheckResponseDto;
import com.nerdysoft.issuer.authorization.exception.DependencyUnavailableException;
import com.nerdysoft.issuer.authorization.model.AuthorizationRequest;
import com.nerdysoft.issuer.authorization.model.CardCheck;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@RequiredArgsConstructor
public class HttpCardClient implements CardClient {

    private final RestClient rest;

    @Override
    public CardCheck check(AuthorizationRequest request) {
        CardCheckRequestDto body = new CardCheckRequestDto(request.panToken(), request.expiry(), request.amount(),
                request.currency());
        CardCheckResponseDto response;
        try {
            response = rest.post().uri("/internal/v1/cards/check")
                    .body(body).retrieve().body(CardCheckResponseDto.class);
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("card-service", e);
        }
        if (response == null) {
            throw new DependencyUnavailableException("card-service", null);
        }
        return new CardCheck(response.outcome(), response.cardId(), response.accountId());
    }
}
