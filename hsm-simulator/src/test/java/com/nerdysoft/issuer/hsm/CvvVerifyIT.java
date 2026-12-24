package com.nerdysoft.issuer.hsm;

import static org.assertj.core.api.Assertions.assertThat;

import com.nerdysoft.issuer.hsm.dto.CvvVerifyRequest;
import com.nerdysoft.issuer.hsm.model.CvvResult;
import com.nerdysoft.issuer.hsm.service.CvvService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CvvVerifyIT {

    @Autowired
    private CvvService cvv;

    @Test
    void seededCvvPassesAndAnyOtherFails() {
        assertThat(cvv.verify(new CvvVerifyRequest("4111111111111111", "2812", "123"))).isEqualTo(CvvResult.PASS);
        assertThat(cvv.verify(new CvvVerifyRequest("4111111111111111", "2812", "999"))).isEqualTo(CvvResult.FAIL);
        assertThat(cvv.verify(new CvvVerifyRequest("5555555555554444", "2812", "123"))).isEqualTo(CvvResult.FAIL);
    }
}
