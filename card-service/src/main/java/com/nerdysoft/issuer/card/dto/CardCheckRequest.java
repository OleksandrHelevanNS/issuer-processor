package com.nerdysoft.issuer.card.dto;

import java.util.UUID;

public record CardCheckRequest(UUID panToken, String expiry, long amount, String currency) {
}
