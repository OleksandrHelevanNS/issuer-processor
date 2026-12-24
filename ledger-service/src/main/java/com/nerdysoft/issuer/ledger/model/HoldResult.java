package com.nerdysoft.issuer.ledger.model;

import java.util.UUID;

public record HoldResult(HoldOutcome outcome, UUID holdId, Long availableBalance) {

    public static HoldResult of(HoldOutcome outcome) {
        return new HoldResult(outcome, null, null);
    }
}
