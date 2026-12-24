package com.nerdysoft.issuer.hsm.service;

import com.nerdysoft.issuer.hsm.dto.CvvVerifyRequest;
import com.nerdysoft.issuer.hsm.model.CvvResult;

public interface CvvService {

    CvvResult verify(CvvVerifyRequest request);
}
