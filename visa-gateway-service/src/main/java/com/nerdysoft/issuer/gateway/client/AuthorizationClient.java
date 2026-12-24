package com.nerdysoft.issuer.gateway.client;

import com.nerdysoft.issuer.gateway.dto.AuthorizationRequestDto;
import com.nerdysoft.issuer.gateway.model.GatewayResponse;
import com.nerdysoft.issuer.gateway.model.TransactionKey;

public interface AuthorizationClient {

    GatewayResponse authorize(AuthorizationRequestDto request);

    GatewayResponse reverse(TransactionKey original);
}
