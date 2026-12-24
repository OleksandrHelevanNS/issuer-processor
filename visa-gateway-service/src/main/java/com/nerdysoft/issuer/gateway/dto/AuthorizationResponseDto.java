package com.nerdysoft.issuer.gateway.dto;

import java.util.UUID;

public record AuthorizationResponseDto(UUID authorizationId, String status, String responseCode, String approvalCode,
                                       String declineReason) {
}
