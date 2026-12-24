package com.nerdysoft.issuer.card.dto;

import com.nerdysoft.issuer.card.model.CardCheckOutcome;
import java.util.UUID;

public record CardCheckResponse(CardCheckOutcome outcome, UUID cardId, UUID accountId) {
}
