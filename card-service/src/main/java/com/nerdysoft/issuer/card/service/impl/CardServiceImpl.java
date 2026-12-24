package com.nerdysoft.issuer.card.service.impl;

import com.nerdysoft.issuer.card.config.CardProperties;
import com.nerdysoft.issuer.card.dto.CardCheckRequest;
import com.nerdysoft.issuer.card.dto.CardCheckResponse;
import com.nerdysoft.issuer.card.model.Card;
import com.nerdysoft.issuer.card.model.CardCheckOutcome;
import com.nerdysoft.issuer.card.model.CardStatus;
import com.nerdysoft.issuer.card.service.CardService;
import java.time.Clock;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private static final DateTimeFormatter EXPIRY = DateTimeFormatter.ofPattern("yyMM");

    private final CardProperties properties;
    private final Clock clock;

    @Override
    public CardCheckResponse check(CardCheckRequest request) {
        return properties.cards().stream()
                .filter(card -> card.panToken().equals(request.panToken()))
                .findFirst()
                .map(card -> new CardCheckResponse(outcome(card, request), card.id(), card.accountId()))
                .orElse(new CardCheckResponse(CardCheckOutcome.CARD_NOT_FOUND, null, null));
    }

    private CardCheckOutcome outcome(Card card, CardCheckRequest request) {
        if (card.status() != CardStatus.ACTIVE) {
            return CardCheckOutcome.CARD_BLOCKED;
        }
        if (YearMonth.parse(card.expiry(), EXPIRY).isBefore(YearMonth.now(clock))) {
            return CardCheckOutcome.CARD_EXPIRED;
        }
        if (request.expiry() != null && !request.expiry().equals(card.expiry())) {
            return CardCheckOutcome.EXPIRY_MISMATCH;
        }
        if (request.amount() > card.singleLimit()) {
            return CardCheckOutcome.LIMIT_EXCEEDED;
        }
        return CardCheckOutcome.APPROVED;
    }
}
