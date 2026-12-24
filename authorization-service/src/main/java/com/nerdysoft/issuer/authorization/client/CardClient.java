package com.nerdysoft.issuer.authorization.client;

import com.nerdysoft.issuer.authorization.model.AuthorizationRequest;
import com.nerdysoft.issuer.authorization.model.CardCheck;

public interface CardClient {

    CardCheck check(AuthorizationRequest request);
}
