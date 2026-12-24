package com.nerdysoft.issuer.ledger.scheduler;

import com.nerdysoft.issuer.ledger.service.LedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HoldExpiryScheduler {

    private final LedgerService ledger;

    @Scheduled(fixedDelayString = "${issuer.holds.expiry-check-interval}")
    public void releaseExpired() {
        ledger.releaseExpired();
    }
}
