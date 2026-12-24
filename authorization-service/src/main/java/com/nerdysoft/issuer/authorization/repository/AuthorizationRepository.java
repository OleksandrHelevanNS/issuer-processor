package com.nerdysoft.issuer.authorization.repository;

import com.nerdysoft.issuer.authorization.model.Authorization;
import com.nerdysoft.issuer.authorization.model.TransactionKey;
import java.util.Optional;
import java.util.UUID;

public interface AuthorizationRepository {

    Optional<Authorization> findById(UUID id);

    Optional<Authorization> findByKey(TransactionKey key);

    void insert(Authorization authorization);

    boolean update(Authorization authorization);
}
