package com.nerdysoft.issuer.authorization.service;

import com.nerdysoft.issuer.authorization.model.AuthorizationRequest;
import com.nerdysoft.issuer.authorization.model.AuthorizationResult;
import com.nerdysoft.issuer.authorization.model.TransactionKey;

public interface AuthorizationService {

    AuthorizationResult authorize(AuthorizationRequest request);

    AuthorizationResult reverse(TransactionKey original);
}
