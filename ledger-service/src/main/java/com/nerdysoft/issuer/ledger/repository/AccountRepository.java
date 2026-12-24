package com.nerdysoft.issuer.ledger.repository;

import com.nerdysoft.issuer.ledger.model.Account;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

    Optional<Account> findById(UUID id);

    Optional<Account> lockById(UUID id);

    void changeReserved(UUID id, long delta);
}
