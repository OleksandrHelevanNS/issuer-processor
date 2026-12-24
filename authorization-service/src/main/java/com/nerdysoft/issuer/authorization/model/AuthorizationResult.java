package com.nerdysoft.issuer.authorization.model;

import java.util.UUID;

public record AuthorizationResult(UUID authorizationId, AuthorizationStatus status, ResponseCode responseCode,
                                  String approvalCode, String declineReason) {

    public static AuthorizationResult of(Authorization authorization) {
        ResponseCode code = authorization.getResponseCode() != null
                ? authorization.getResponseCode() : ResponseCode.ISSUER_UNAVAILABLE;
        return new AuthorizationResult(authorization.getId(), authorization.getStatus(), code,
                authorization.getApprovalCode(), authorization.getDeclineReason());
    }
}
