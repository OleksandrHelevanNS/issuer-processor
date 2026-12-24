package com.nerdysoft.issuer.gateway.model;

import java.util.UUID;

public record GatewayResponse(String responseCode, String approvalCode, UUID authorizationId) {

    public static final String INVALID_CARD = "14";
    public static final String FORMAT_ERROR = "30";
    public static final String ISSUER_UNAVAILABLE = "91";

    public static GatewayResponse of(String responseCode) {
        return new GatewayResponse(responseCode, null, null);
    }
}
