package com.nerdysoft.issuer.ledger.mapper;

import com.nerdysoft.issuer.ledger.dto.AccountResponse;
import com.nerdysoft.issuer.ledger.dto.HoldDto;
import com.nerdysoft.issuer.ledger.dto.HoldRequest;
import com.nerdysoft.issuer.ledger.dto.HoldResponse;
import com.nerdysoft.issuer.ledger.model.Account;
import com.nerdysoft.issuer.ledger.model.Hold;
import com.nerdysoft.issuer.ledger.model.HoldCommand;
import com.nerdysoft.issuer.ledger.model.HoldResult;
import org.springframework.stereotype.Component;

@Component
public class LedgerMapper {

    public HoldCommand toCommand(HoldRequest request) {
        return new HoldCommand(request.authorizationId(), request.accountId(), request.amount(), request.currency(),
                request.description());
    }

    public HoldResponse toResponse(HoldResult result) {
        return new HoldResponse(result.outcome().name(), result.holdId(), result.availableBalance());
    }

    public AccountResponse toResponse(Account account) {
        return new AccountResponse(account.id(), account.number(), account.currency(), account.balance(),
                account.reserved(), account.available(), account.status().name());
    }

    public HoldDto toDto(Hold hold) {
        return new HoldDto(hold.id(), hold.authorizationId(), hold.amount(), hold.currency(), hold.description(),
                hold.status().name(), hold.createdAt(), hold.expiresAt(), hold.releasedAt());
    }
}
