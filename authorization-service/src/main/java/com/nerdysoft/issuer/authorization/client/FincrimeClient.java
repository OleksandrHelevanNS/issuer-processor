package com.nerdysoft.issuer.authorization.client;

import com.nerdysoft.issuer.authorization.model.Authorization;
import com.nerdysoft.issuer.authorization.model.FraudVerdict;

public interface FincrimeClient {

    FraudVerdict screen(Authorization authorization);
}
