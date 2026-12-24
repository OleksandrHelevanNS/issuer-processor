package com.nerdysoft.issuer.ledger.model;

import java.time.Instant;
import java.util.UUID;

public record Hold(UUID id, UUID authorizationId, UUID accountId, long amount, String currency, String description,
                   HoldStatus status, Instant createdAt, Instant expiresAt, Instant releasedAt) {

    public static Hold active(HoldCommand command, Instant now, Instant expiresAt) {
        return new Hold(UUID.randomUUID(), command.authorizationId(), command.accountId(), command.amount(),
                command.currency(), command.description(), HoldStatus.ACTIVE, now, expiresAt, null);
    }

    public static Hold releasedBeforeReserve(UUID authorizationId, Instant now) {
        return new Hold(UUID.randomUUID(), authorizationId, null, 0, null, null, HoldStatus.RELEASED, now, null, now);
    }
}
