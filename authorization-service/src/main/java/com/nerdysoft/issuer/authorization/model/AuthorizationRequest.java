package com.nerdysoft.issuer.authorization.model;

import java.util.UUID;

public record AuthorizationRequest(String mti, String processingCode, long amount, String currency,
                                   TransactionKey key, String rrn, Merchant merchant, UUID panToken,
                                   String maskedPan, String expiry, Channel channel, SecurityChecks securityChecks) {

    public AuthorizationRequest {
        if (key == null || merchant == null || panToken == null || maskedPan == null) {
            throw new IllegalArgumentException("key, merchant, panToken and maskedPan are required");
        }
        if (mti == null || !mti.matches("[0-9]{4}")) {
            throw new IllegalArgumentException("mti must be 4 digits");
        }
        if (processingCode == null || !processingCode.matches("[0-9]{6}")) {
            throw new IllegalArgumentException("processingCode must be 6 digits");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (currency == null || !currency.matches("[0-9]{3}")) {
            throw new IllegalArgumentException("currency must be ISO 4217 numeric");
        }
        securityChecks = securityChecks == null ? new SecurityChecks(null, null, null) : securityChecks;
    }
}
