package com.nerdysoft.issuer.gateway.controller;

import com.nerdysoft.issuer.gateway.dto.CardAuthorizationRequest;
import com.nerdysoft.issuer.gateway.dto.CardAuthorizationResponse;
import com.nerdysoft.issuer.gateway.dto.CardReversalRequest;
import com.nerdysoft.issuer.gateway.mapper.CardRequestMapper;
import com.nerdysoft.issuer.gateway.model.CardTransaction;
import com.nerdysoft.issuer.gateway.model.TransactionKey;
import com.nerdysoft.issuer.gateway.service.GatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GatewayController {

    private final GatewayService gateway;
    private final CardRequestMapper mapper;

    @PostMapping("/authorizations")
    CardAuthorizationResponse authorize(@RequestBody CardAuthorizationRequest request) {
        CardTransaction transaction = mapper.toTransaction(request);
        return mapper.toResponse(gateway.authorize(transaction), transaction.key());
    }

    @PostMapping("/reversals")
    CardAuthorizationResponse reverse(@RequestBody CardReversalRequest request) {
        TransactionKey original = mapper.toKey(request);
        return mapper.toResponse(gateway.reverse(original), original);
    }
}
