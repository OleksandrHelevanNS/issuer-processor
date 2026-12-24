package com.nerdysoft.issuer.gateway.dto;

public record CardAuthorizationRequest(String pan, String expiry, String cvv2, long amount, String currency,
                                       String merchantName, String mcc, String country, String posEntryMode) {

    @Override
    public String toString() {
        return "CardAuthorizationRequest[pan=***]";
    }
}
