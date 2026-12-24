package com.nerdysoft.issuer.card.service;

import com.nerdysoft.issuer.card.dto.CardCheckRequest;
import com.nerdysoft.issuer.card.dto.CardCheckResponse;

public interface CardService {

    CardCheckResponse check(CardCheckRequest request);
}
