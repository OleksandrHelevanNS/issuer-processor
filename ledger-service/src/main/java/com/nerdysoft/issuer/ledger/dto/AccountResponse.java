package com.nerdysoft.issuer.ledger.dto;

import java.util.UUID;

public record AccountResponse(UUID id, String number, String currency, long balance, long reserved,
                              long availableBalance, String status) {
}
