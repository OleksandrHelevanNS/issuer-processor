package com.nerdysoft.issuer.gateway.dto;

import com.nerdysoft.issuer.gateway.model.CheckResult;
import java.time.Instant;
import java.util.UUID;

public record AuthorizationRequestDto(String mti, String processingCode, long amount, String currency,
                                      String acquirerId, String stan, Instant transmittedAt, String rrn,
                                      String terminalId, String merchantId, String merchantName, String mcc,
                                      String country, UUID panToken, String maskedPan, String expiry, String channel,
                                      CheckResult cvv, CheckResult pin, CheckResult arqc) {
}
