package com.nerdysoft.issuer.gateway.client;

import com.nerdysoft.issuer.gateway.model.PanToken;
import java.util.Optional;

public interface TokenVaultClient {

    Optional<PanToken> tokenize(String pan);
}
