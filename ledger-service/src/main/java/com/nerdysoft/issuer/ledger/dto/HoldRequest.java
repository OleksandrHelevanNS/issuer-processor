package com.nerdysoft.issuer.ledger.dto;

import java.util.UUID;

public record HoldRequest(UUID authorizationId, UUID accountId, long amount, String currency, String description) {
}
