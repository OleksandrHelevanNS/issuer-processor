package com.nerdysoft.issuer.ledger.repository;

import com.nerdysoft.issuer.ledger.model.Account;
import com.nerdysoft.issuer.ledger.model.AccountStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JdbcAccountRepository implements AccountRepository {

    private static final String SELECT = "SELECT id, number, currency, balance, reserved, status FROM account WHERE id = :id";

    private final JdbcClient jdbc;

    @Override
    public Optional<Account> findById(UUID id) {
        return jdbc.sql(SELECT).param("id", id).query(JdbcAccountRepository::map).optional();
    }

    @Override
    public Optional<Account> lockById(UUID id) {
        return jdbc.sql(SELECT + " FOR UPDATE").param("id", id).query(JdbcAccountRepository::map).optional();
    }

    @Override
    public void changeReserved(UUID id, long delta) {
        jdbc.sql("UPDATE account SET reserved = reserved + :delta, updated_at = now() WHERE id = :id")
                .param("delta", delta)
                .param("id", id)
                .update();
    }

    private static Account map(ResultSet rs, int row) throws SQLException {
        return new Account(rs.getObject("id", UUID.class), rs.getString("number"), rs.getString("currency"),
                rs.getLong("balance"), rs.getLong("reserved"), AccountStatus.valueOf(rs.getString("status")));
    }
}
