package com.nerdysoft.issuer.gateway.dto;

import java.time.Instant;
import java.util.UUID;

public record CardAuthorizationResponse(UUID authorizationId, String responseCode, String approvalCode,
                                        String acquirerId, String stan, Instant transmittedAt) {
}
