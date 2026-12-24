package com.nerdysoft.issuer.authorization.model;

import java.time.Instant;

public record TransactionKey(String acquirerId, String stan, Instant transmittedAt) {

    public TransactionKey {
        if (acquirerId == null || stan == null || transmittedAt == null) {
            throw new IllegalArgumentException("acquirerId, stan and transmittedAt are required");
        }
    }
}
