package com.nerdysoft.issuer.authorization.model;

public enum CardOutcome {
    APPROVED, CARD_NOT_FOUND, CARD_BLOCKED, CARD_EXPIRED, EXPIRY_MISMATCH, LIMIT_EXCEEDED
}
