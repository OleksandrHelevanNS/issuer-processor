package com.nerdysoft.issuer.authorization.dto;

import java.time.Instant;

public record ReversalRequestDto(String acquirerId, String stan, Instant transmittedAt) {
}
