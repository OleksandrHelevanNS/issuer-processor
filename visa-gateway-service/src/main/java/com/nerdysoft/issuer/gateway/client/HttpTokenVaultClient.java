package com.nerdysoft.issuer.gateway.client;

import com.nerdysoft.issuer.gateway.dto.TokenResponse;
import com.nerdysoft.issuer.gateway.dto.TokenizeRequest;
import com.nerdysoft.issuer.gateway.exception.DependencyUnavailableException;
import com.nerdysoft.issuer.gateway.model.PanToken;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@RequiredArgsConstructor
public class HttpTokenVaultClient implements TokenVaultClient {

    private final RestClient rest;

    @Override
    public Optional<PanToken> tokenize(String pan) {
        try {
            TokenResponse response = rest.post().uri("/internal/v1/tokens").body(new TokenizeRequest(pan))
                    .retrieve().body(TokenResponse.class);
            return Optional.ofNullable(response).map(token -> new PanToken(token.panToken(), token.maskedPan()));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            throw new DependencyUnavailableException("token-vault-service", e);
        }
    }
}
