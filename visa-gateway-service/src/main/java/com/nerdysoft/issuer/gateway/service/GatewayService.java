package com.nerdysoft.issuer.gateway.service;

import com.nerdysoft.issuer.gateway.model.CardTransaction;
import com.nerdysoft.issuer.gateway.model.GatewayResponse;
import com.nerdysoft.issuer.gateway.model.TransactionKey;

public interface GatewayService {

    GatewayResponse authorize(CardTransaction transaction);

    GatewayResponse reverse(TransactionKey original);
}
