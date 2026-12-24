package com.nerdysoft.issuer.card.controller;

import com.nerdysoft.issuer.card.dto.CardCheckRequest;
import com.nerdysoft.issuer.card.dto.CardCheckResponse;
import com.nerdysoft.issuer.card.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cards;

    @PostMapping("/check")
    CardCheckResponse check(@RequestBody CardCheckRequest request) {
        return cards.check(request);
    }
}
