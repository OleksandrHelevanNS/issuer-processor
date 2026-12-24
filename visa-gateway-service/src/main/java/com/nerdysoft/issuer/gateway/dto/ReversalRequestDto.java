package com.nerdysoft.issuer.gateway.dto;

import java.time.Instant;

public record ReversalRequestDto(String acquirerId, String stan, Instant transmittedAt) {
}
