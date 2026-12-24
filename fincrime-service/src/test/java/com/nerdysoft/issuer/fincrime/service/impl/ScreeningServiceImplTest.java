package com.nerdysoft.issuer.fincrime.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import com.nerdysoft.issuer.fincrime.config.ScreeningProperties;
import com.nerdysoft.issuer.fincrime.dto.ScreeningRequest;
import com.nerdysoft.issuer.fincrime.model.Verdict;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ScreeningServiceImplTest {

    private final ScreeningServiceImpl service = new ScreeningServiceImpl(
            new ScreeningProperties(500_000, Set.of("7995"), Set.of("408")));

    @Test
    void allowsOrdinaryPurchase() {
        assertThat(service.screen(request(10_000, "5411", "804")).verdict()).isEqualTo(Verdict.ALLOW);
    }

    @Test
    void blocksLargeAmountBlockedMccAndCountry() {
        assertThat(service.screen(request(500_001, "5411", "804")).reason()).isEqualTo("AMOUNT_TOO_HIGH");
        assertThat(service.screen(request(100, "7995", "804")).reason()).isEqualTo("BLOCKED_MCC");
        assertThat(service.screen(request(100, "5411", "408")).reason()).isEqualTo("BLOCKED_COUNTRY");
    }

    private static ScreeningRequest request(long amount, String mcc, String country) {
        return new ScreeningRequest(UUID.randomUUID(), UUID.randomUUID(), amount, "980", mcc, country);
    }
}
