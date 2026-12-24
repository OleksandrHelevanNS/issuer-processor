package com.nerdysoft.issuer.ledger.service;

import com.nerdysoft.issuer.ledger.model.Account;
import com.nerdysoft.issuer.ledger.model.Hold;
import com.nerdysoft.issuer.ledger.model.HoldCommand;
import com.nerdysoft.issuer.ledger.model.HoldResult;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LedgerService {

    HoldResult reserve(HoldCommand command);

    HoldResult release(UUID authorizationId);

    int releaseExpired();

    Optional<Account> account(UUID accountId);

    List<Hold> holds(UUID accountId);
}
