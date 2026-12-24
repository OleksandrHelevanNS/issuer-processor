package com.nerdysoft.issuer.vault.dto;

import java.util.UUID;

public record TokenResponse(UUID panToken, String maskedPan) {
}
