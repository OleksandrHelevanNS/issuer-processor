package com.nerdysoft.issuer.gateway.model;

import java.time.Instant;

public record TransactionKey(String acquirerId, String stan, Instant transmittedAt) {
}
