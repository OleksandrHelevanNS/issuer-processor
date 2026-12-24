package com.nerdysoft.issuer.fincrime.dto;

import com.nerdysoft.issuer.fincrime.model.Verdict;

public record ScreeningResponse(Verdict verdict, String reason) {
}
