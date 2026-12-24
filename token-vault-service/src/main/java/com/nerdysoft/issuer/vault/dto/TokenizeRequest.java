package com.nerdysoft.issuer.vault.dto;

public record TokenizeRequest(String pan) {

    @Override
    public String toString() {
        return "TokenizeRequest[pan=***]";
    }
}
