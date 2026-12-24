package com.nerdysoft.issuer.hsm.dto;

public record CvvVerifyRequest(String pan, String expiry, String cvv2) {

    @Override
    public String toString() {
        return "CvvVerifyRequest[pan=***, expiry=" + expiry + ", cvv2=***]";
    }
}
