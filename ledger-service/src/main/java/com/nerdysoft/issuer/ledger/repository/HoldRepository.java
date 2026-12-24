package com.nerdysoft.issuer.ledger.repository;

import com.nerdysoft.issuer.ledger.model.Hold;
import com.nerdysoft.issuer.ledger.model.HoldStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HoldRepository {

    Optional<Hold> findByAuthorizationId(UUID authorizationId);

    Optional<Hold> lockByAuthorizationId(UUID authorizationId);

    List<Hold> findByAccountId(UUID accountId);

    List<Hold> lockExpired(Instant now, int limit);

    void insert(Hold hold);

    boolean insertIfAbsent(Hold hold);

    void close(UUID id, HoldStatus status, Instant at);
}
