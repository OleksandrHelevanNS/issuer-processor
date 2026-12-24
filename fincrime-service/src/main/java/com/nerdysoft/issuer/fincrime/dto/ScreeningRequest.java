package com.nerdysoft.issuer.fincrime.dto;

import java.util.UUID;

public record ScreeningRequest(UUID authorizationId, UUID cardId, long amount, String currency, String mcc,
                               String country) {
}
