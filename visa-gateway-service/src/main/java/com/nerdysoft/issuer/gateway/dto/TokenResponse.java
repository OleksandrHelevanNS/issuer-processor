package com.nerdysoft.issuer.gateway.dto;

import java.util.UUID;

public record TokenResponse(UUID panToken, String maskedPan) {
}
