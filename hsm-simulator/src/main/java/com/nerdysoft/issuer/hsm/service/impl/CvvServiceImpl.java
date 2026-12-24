package com.nerdysoft.issuer.hsm.service.impl;

import com.nerdysoft.issuer.hsm.config.HsmProperties;
import com.nerdysoft.issuer.hsm.dto.CvvVerifyRequest;
import com.nerdysoft.issuer.hsm.model.CvvResult;
import com.nerdysoft.issuer.hsm.service.CvvService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CvvServiceImpl implements CvvService {

    private final HsmProperties properties;

    @Override
    public CvvResult verify(CvvVerifyRequest request) {
        String expected = properties.cvv2().get(request.pan());
        return expected != null && expected.equals(request.cvv2()) ? CvvResult.PASS : CvvResult.FAIL;
    }
}
