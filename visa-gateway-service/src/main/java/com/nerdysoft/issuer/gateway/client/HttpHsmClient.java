package com.nerdysoft.issuer.gateway.client;

import com.nerdysoft.issuer.gateway.dto.CvvVerifyRequest;
import com.nerdysoft.issuer.gateway.dto.CvvVerifyResponse;
import com.nerdysoft.issuer.gateway.model.CheckResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@RequiredArgsConstructor
public class HttpHsmClient implements HsmClient {

    private final RestClient rest;

    @Override
    public CheckResult verifyCvv(String pan, String expiry, String cvv2) {
        try {
            CvvVerifyResponse response = rest.post().uri("/internal/v1/cvv/verify")
                    .body(new CvvVerifyRequest(pan, expiry, cvv2)).retrieve().body(CvvVerifyResponse.class);
            return response == null || response.result() == null ? CheckResult.UNAVAILABLE : response.result();
        } catch (RestClientException e) {
            log.warn("HSM is unavailable: {}", e.getMessage());
            return CheckResult.UNAVAILABLE;
        }
    }
}
