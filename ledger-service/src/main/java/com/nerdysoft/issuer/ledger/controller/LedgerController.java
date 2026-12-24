package com.nerdysoft.issuer.ledger.controller;

import com.nerdysoft.issuer.ledger.dto.AccountResponse;
import com.nerdysoft.issuer.ledger.dto.HoldDto;
import com.nerdysoft.issuer.ledger.dto.HoldRequest;
import com.nerdysoft.issuer.ledger.dto.HoldResponse;
import com.nerdysoft.issuer.ledger.mapper.LedgerMapper;
import com.nerdysoft.issuer.ledger.service.LedgerService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1")
@RequiredArgsConstructor
public class LedgerController {

    private final LedgerService ledger;
    private final LedgerMapper mapper;

    @PostMapping("/holds")
    HoldResponse reserve(@RequestBody HoldRequest request) {
        return mapper.toResponse(ledger.reserve(mapper.toCommand(request)));
    }

    @PostMapping("/holds/{authorizationId}/release")
    HoldResponse release(@PathVariable UUID authorizationId) {
        return mapper.toResponse(ledger.release(authorizationId));
    }

    @GetMapping("/accounts/{accountId}")
    ResponseEntity<AccountResponse> account(@PathVariable UUID accountId) {
        return ResponseEntity.of(ledger.account(accountId).map(mapper::toResponse));
    }

    @GetMapping("/accounts/{accountId}/holds")
    List<HoldDto> holds(@PathVariable UUID accountId) {
        return ledger.holds(accountId).stream().map(mapper::toDto).toList();
    }
}
