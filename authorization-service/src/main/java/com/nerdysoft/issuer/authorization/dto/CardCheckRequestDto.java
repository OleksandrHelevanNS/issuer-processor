package com.nerdysoft.issuer.authorization.dto;

import java.util.UUID;

public record CardCheckRequestDto(UUID panToken, String expiry, long amount, String currency) {
}
