package com.nerdysoft.issuer.authorization.dto;

import com.nerdysoft.issuer.authorization.model.CardOutcome;
import java.util.UUID;

public record CardCheckResponseDto(CardOutcome outcome, UUID cardId, UUID accountId) {
}
