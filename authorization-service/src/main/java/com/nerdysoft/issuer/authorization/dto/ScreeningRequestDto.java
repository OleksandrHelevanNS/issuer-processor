package com.nerdysoft.issuer.authorization.dto;

import java.util.UUID;

public record ScreeningRequestDto(UUID authorizationId, UUID cardId, long amount, String currency, String mcc, String country) {
}
