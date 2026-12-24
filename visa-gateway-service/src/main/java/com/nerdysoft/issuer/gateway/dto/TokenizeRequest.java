package com.nerdysoft.issuer.gateway.dto;

public record TokenizeRequest(String pan) {

    @Override
    public String toString() {
        return "TokenizeRequest[pan=***]";
    }
}
