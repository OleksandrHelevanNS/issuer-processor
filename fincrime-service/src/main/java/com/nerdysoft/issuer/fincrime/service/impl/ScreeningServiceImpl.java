package com.nerdysoft.issuer.fincrime.service.impl;

import com.nerdysoft.issuer.fincrime.config.ScreeningProperties;
import com.nerdysoft.issuer.fincrime.dto.ScreeningRequest;
import com.nerdysoft.issuer.fincrime.dto.ScreeningResponse;
import com.nerdysoft.issuer.fincrime.model.Verdict;
import com.nerdysoft.issuer.fincrime.service.ScreeningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ScreeningServiceImpl implements ScreeningService {

    private final ScreeningProperties properties;

    @Override
    public ScreeningResponse screen(ScreeningRequest request) {
        ScreeningResponse response = decide(request);
        log.info("Authorization {} screened: {} {}", request.authorizationId(), response.verdict(), response.reason());
        return response;
    }

    private ScreeningResponse decide(ScreeningRequest request) {
        if (request.amount() > properties.maxAmount()) {
            return new ScreeningResponse(Verdict.BLOCK, "AMOUNT_TOO_HIGH");
        }
        if (properties.blockedMccs().contains(request.mcc())) {
            return new ScreeningResponse(Verdict.BLOCK, "BLOCKED_MCC");
        }
        if (properties.blockedCountries().contains(request.country())) {
            return new ScreeningResponse(Verdict.BLOCK, "BLOCKED_COUNTRY");
        }
        return new ScreeningResponse(Verdict.ALLOW, null);
    }
}
