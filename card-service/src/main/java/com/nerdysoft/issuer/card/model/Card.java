package com.nerdysoft.issuer.card.model;

import java.util.UUID;

public record Card(UUID id, UUID panToken, UUID accountId, CardStatus status, String expiry, long singleLimit) {
}
