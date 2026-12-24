package com.nerdysoft.issuer.gateway.dto;

import com.nerdysoft.issuer.gateway.model.CheckResult;

public record CvvVerifyResponse(CheckResult result) {
}
