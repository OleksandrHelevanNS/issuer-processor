package com.nerdysoft.issuer.gateway.model;

public record CardTransaction(String mti, String processingCode, String pan, String expiry, String cvv2, long amount,
                              String currency, TransactionKey key, String rrn, String terminalId, String merchantId,
                              String merchantName, String mcc, String country, String posEntryMode) {

    public CardTransaction {
        if (pan == null || !pan.matches("[0-9]{12,19}")) {
            throw new IllegalArgumentException("pan must be 12-19 digits");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (key == null || key.stan() == null || key.transmittedAt() == null || key.acquirerId() == null) {
            throw new IllegalArgumentException("acquirerId, stan and transmission time are required");
        }
    }

    public String maskedPan() {
        return pan.substring(0, 6) + "*".repeat(pan.length() - 10) + pan.substring(pan.length() - 4);
    }

    @Override
    public String toString() {
        return "CardTransaction[" + mti + " stan=" + key.stan() + " pan=" + maskedPan() + " amount=" + amount + " "
                + currency + " merchant=" + merchantName + "]";
    }
}
