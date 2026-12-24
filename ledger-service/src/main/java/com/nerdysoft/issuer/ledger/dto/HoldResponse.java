package com.nerdysoft.issuer.ledger.dto;

import java.util.UUID;

public record HoldResponse(String outcome, UUID holdId, Long availableBalance) {
}
