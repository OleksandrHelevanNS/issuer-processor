package com.nerdysoft.issuer.authorization.client;

import com.nerdysoft.issuer.authorization.model.Authorization;
import com.nerdysoft.issuer.authorization.model.HoldOutcome;
import java.util.UUID;

public interface LedgerClient {

    HoldOutcome reserve(Authorization authorization);

    void release(UUID authorizationId);
}
