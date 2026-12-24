package com.nerdysoft.issuer.card.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import com.nerdysoft.issuer.card.config.CardProperties;
import com.nerdysoft.issuer.card.dto.CardCheckRequest;
import com.nerdysoft.issuer.card.model.Card;
import com.nerdysoft.issuer.card.model.CardCheckOutcome;
import com.nerdysoft.issuer.card.model.CardStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CardServiceImplTest {

    private static final UUID ACTIVE = UUID.randomUUID();
    private static final UUID BLOCKED = UUID.randomUUID();
    private static final UUID EXPIRED = UUID.randomUUID();

    private final CardServiceImpl service = new CardServiceImpl(new CardProperties(List.of(
            new Card(UUID.randomUUID(), ACTIVE, UUID.randomUUID(), CardStatus.ACTIVE, "2812", 1_000),
            new Card(UUID.randomUUID(), BLOCKED, UUID.randomUUID(), CardStatus.BLOCKED, "2812", 1_000),
            new Card(UUID.randomUUID(), EXPIRED, UUID.randomUUID(), CardStatus.ACTIVE, "2412", 1_000))),
            Clock.fixed(Instant.parse("2026-12-24T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void approvesActiveCardWithinLimit() {
        assertThat(outcome(ACTIVE, "2812", 1_000)).isEqualTo(CardCheckOutcome.APPROVED);
    }

    @Test
    void reportsEveryReasonToDecline() {
        assertThat(outcome(UUID.randomUUID(), "2812", 1)).isEqualTo(CardCheckOutcome.CARD_NOT_FOUND);
        assertThat(outcome(BLOCKED, "2812", 1)).isEqualTo(CardCheckOutcome.CARD_BLOCKED);
        assertThat(outcome(EXPIRED, "2412", 1)).isEqualTo(CardCheckOutcome.CARD_EXPIRED);
        assertThat(outcome(ACTIVE, "2701", 1)).isEqualTo(CardCheckOutcome.EXPIRY_MISMATCH);
        assertThat(outcome(ACTIVE, "2812", 1_001)).isEqualTo(CardCheckOutcome.LIMIT_EXCEEDED);
    }

    private CardCheckOutcome outcome(UUID token, String expiry, long amount) {
        return service.check(new CardCheckRequest(token, expiry, amount, "980")).outcome();
    }
}
