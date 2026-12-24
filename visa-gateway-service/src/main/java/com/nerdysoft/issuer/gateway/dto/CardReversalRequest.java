package com.nerdysoft.issuer.gateway.dto;

import java.time.Instant;

public record CardReversalRequest(String acquirerId, String stan, Instant transmittedAt) {
}
