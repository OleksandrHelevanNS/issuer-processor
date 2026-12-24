package com.nerdysoft.issuer.ledger.dto;

import java.time.Instant;
import java.util.UUID;

public record HoldDto(UUID id, UUID authorizationId, long amount, String currency, String description, String status,
                      Instant createdAt, Instant expiresAt, Instant releasedAt) {
}
