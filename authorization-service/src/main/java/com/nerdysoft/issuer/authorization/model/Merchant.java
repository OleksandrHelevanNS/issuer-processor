package com.nerdysoft.issuer.authorization.model;

public record Merchant(String terminalId, String merchantId, String merchantName, String mcc, String country) {
}
