package com.nerdysoft.issuer.fincrime.service;

import com.nerdysoft.issuer.fincrime.dto.ScreeningRequest;
import com.nerdysoft.issuer.fincrime.dto.ScreeningResponse;

public interface ScreeningService {

    ScreeningResponse screen(ScreeningRequest request);
}
