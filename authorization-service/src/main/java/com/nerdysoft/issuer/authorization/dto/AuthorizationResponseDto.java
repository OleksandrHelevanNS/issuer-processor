package com.nerdysoft.issuer.authorization.dto;

import java.util.UUID;

public record AuthorizationResponseDto(UUID authorizationId, String status, String responseCode, String approvalCode,
                                       String declineReason) {
}
