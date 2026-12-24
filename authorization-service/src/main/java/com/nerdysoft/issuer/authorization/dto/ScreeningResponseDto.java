package com.nerdysoft.issuer.authorization.dto;

import com.nerdysoft.issuer.authorization.model.FraudVerdict;

public record ScreeningResponseDto(FraudVerdict verdict, String reason) {
}
