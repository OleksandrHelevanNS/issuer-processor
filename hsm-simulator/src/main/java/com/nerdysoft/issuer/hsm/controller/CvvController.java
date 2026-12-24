package com.nerdysoft.issuer.hsm.controller;

import com.nerdysoft.issuer.hsm.dto.CvvVerifyRequest;
import com.nerdysoft.issuer.hsm.dto.CvvVerifyResponse;
import com.nerdysoft.issuer.hsm.service.CvvService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1")
@RequiredArgsConstructor
public class CvvController {

    private final CvvService cvv;

    @PostMapping("/cvv/verify")
    CvvVerifyResponse verify(@RequestBody CvvVerifyRequest request) {
        return new CvvVerifyResponse(cvv.verify(request));
    }
}
