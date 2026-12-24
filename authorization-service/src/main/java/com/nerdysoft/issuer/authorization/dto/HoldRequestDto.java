package com.nerdysoft.issuer.authorization.dto;

import java.util.UUID;

public record HoldRequestDto(UUID authorizationId, UUID accountId, long amount, String currency, String description) {
}
