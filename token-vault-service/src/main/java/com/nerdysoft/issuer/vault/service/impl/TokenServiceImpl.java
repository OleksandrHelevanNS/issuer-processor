package com.nerdysoft.issuer.vault.service.impl;

import com.nerdysoft.issuer.vault.config.VaultProperties;
import com.nerdysoft.issuer.vault.dto.TokenResponse;
import com.nerdysoft.issuer.vault.service.TokenService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final VaultProperties properties;

    @Override
    public Optional<TokenResponse> tokenize(String pan) {
        return properties.entries().stream()
                .filter(entry -> entry.pan().equals(pan))
                .findFirst()
                .map(entry -> new TokenResponse(entry.token(), entry.maskedPan()));
    }
}
