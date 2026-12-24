package com.nerdysoft.issuer.authorization.model;

import java.util.UUID;

public record CardCheck(CardOutcome outcome, UUID cardId, UUID accountId) {
}
