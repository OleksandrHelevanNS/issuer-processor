package com.nerdysoft.issuer.authorization.dto;

import com.nerdysoft.issuer.authorization.model.HoldOutcome;
import java.util.UUID;

public record HoldResponseDto(HoldOutcome outcome, UUID holdId, Long availableBalance) {
}
