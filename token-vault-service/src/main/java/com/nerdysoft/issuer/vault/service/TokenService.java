package com.nerdysoft.issuer.vault.service;

import com.nerdysoft.issuer.vault.dto.TokenResponse;
import java.util.Optional;

public interface TokenService {

    Optional<TokenResponse> tokenize(String pan);
}
