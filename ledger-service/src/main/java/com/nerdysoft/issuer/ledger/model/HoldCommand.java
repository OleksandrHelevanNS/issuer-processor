package com.nerdysoft.issuer.ledger.model;

import java.util.UUID;

public record HoldCommand(UUID authorizationId, UUID accountId, long amount, String currency, String description) {

    public HoldCommand {
        if (authorizationId == null || accountId == null) {
            throw new IllegalArgumentException("authorizationId and accountId are required");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (currency == null || !currency.matches("[0-9]{3}")) {
            throw new IllegalArgumentException("currency must be ISO 4217 numeric");
        }
        if (description != null && description.length() > 64) {
            description = description.substring(0, 64);
        }
    }
}
