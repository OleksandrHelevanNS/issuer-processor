package com.nerdysoft.issuer.authorization.model;

import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ResponseCode {
    APPROVED("00"),
    DO_NOT_HONOR("05"),
    INVALID_TRANSACTION("12"),
    INVALID_CARD("14"),
    NO_ORIGINAL("25"),
    INSUFFICIENT_FUNDS("51"),
    EXPIRED_CARD("54"),
    INCORRECT_PIN("55"),
    SUSPECTED_FRAUD("59"),
    EXCEEDS_LIMIT("61"),
    RESTRICTED_CARD("62"),
    CVV_FAILED("82"),
    ISSUER_UNAVAILABLE("91"),
    SYSTEM_ERROR("96");

    private final String code;

    public static ResponseCode of(String code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown response code " + code));
    }
}
