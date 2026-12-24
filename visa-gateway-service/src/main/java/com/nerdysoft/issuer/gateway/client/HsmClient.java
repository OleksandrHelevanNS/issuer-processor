package com.nerdysoft.issuer.gateway.client;

import com.nerdysoft.issuer.gateway.model.CheckResult;

public interface HsmClient {

    CheckResult verifyCvv(String pan, String expiry, String cvv2);
}
