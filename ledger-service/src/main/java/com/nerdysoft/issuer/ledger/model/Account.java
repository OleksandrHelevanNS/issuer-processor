package com.nerdysoft.issuer.ledger.model;

import java.util.UUID;

public record Account(UUID id, String number, String currency, long balance, long reserved, AccountStatus status) {

    public long available() {
        return balance - reserved;
    }
}
