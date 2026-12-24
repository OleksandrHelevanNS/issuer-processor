package com.nerdysoft.issuer.ledger.repository;

import com.nerdysoft.issuer.ledger.model.Hold;
import com.nerdysoft.issuer.ledger.model.HoldStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JdbcHoldRepository implements HoldRepository {

    private static final String COLUMNS = "id, authorization_id, account_id, amount, currency, description, status, "
            + "created_at, expires_at, released_at";

    private final JdbcClient jdbc;

    @Override
    public Optional<Hold> findByAuthorizationId(UUID authorizationId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM hold WHERE authorization_id = :authorizationId")
                .param("authorizationId", authorizationId)
                .query(JdbcHoldRepository::map)
                .optional();
    }

    @Override
    public Optional<Hold> lockByAuthorizationId(UUID authorizationId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM hold WHERE authorization_id = :authorizationId FOR UPDATE")
                .param("authorizationId", authorizationId)
                .query(JdbcHoldRepository::map)
                .optional();
    }

    @Override
    public List<Hold> findByAccountId(UUID accountId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM hold WHERE account_id = :accountId ORDER BY created_at DESC")
                .param("accountId", accountId)
                .query(JdbcHoldRepository::map)
                .list();
    }

    @Override
    public List<Hold> lockExpired(Instant now, int limit) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM hold WHERE status = 'ACTIVE' AND expires_at <= :now"
                        + " ORDER BY expires_at LIMIT :limit FOR UPDATE SKIP LOCKED")
                .param("now", timestamp(now))
                .param("limit", limit)
                .query(JdbcHoldRepository::map)
                .list();
    }

    @Override
    public void insert(Hold hold) {
        bind(insertSql(""), hold).update();
    }

    @Override
    public boolean insertIfAbsent(Hold hold) {
        return bind(insertSql(" ON CONFLICT (authorization_id) DO NOTHING"), hold).update() == 1;
    }

    @Override
    public void close(UUID id, HoldStatus status, Instant at) {
        jdbc.sql("UPDATE hold SET status = :status, released_at = :at WHERE id = :id")
                .param("status", status.name())
                .param("at", timestamp(at))
                .param("id", id)
                .update();
    }

    private JdbcClient.StatementSpec insertSql(String suffix) {
        return jdbc.sql("INSERT INTO hold (" + COLUMNS + ") VALUES (:id, :authorizationId, :accountId, :amount,"
                + " :currency, :description, :status, :createdAt, :expiresAt, :releasedAt)" + suffix);
    }

    private static JdbcClient.StatementSpec bind(JdbcClient.StatementSpec sql, Hold hold) {
        return sql.param("id", hold.id())
                .param("authorizationId", hold.authorizationId())
                .param("accountId", hold.accountId())
                .param("amount", hold.amount())
                .param("currency", hold.currency())
                .param("description", hold.description())
                .param("status", hold.status().name())
                .param("createdAt", timestamp(hold.createdAt()))
                .param("expiresAt", timestamp(hold.expiresAt()))
                .param("releasedAt", timestamp(hold.releasedAt()));
    }

    private static Hold map(ResultSet rs, int row) throws SQLException {
        return new Hold(rs.getObject("id", UUID.class), rs.getObject("authorization_id", UUID.class),
                rs.getObject("account_id", UUID.class), rs.getLong("amount"), rs.getString("currency"),
                rs.getString("description"), HoldStatus.valueOf(rs.getString("status")),
                instant(rs, "created_at"), instant(rs, "expires_at"), instant(rs, "released_at"));
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }

    private static OffsetDateTime timestamp(Instant instant) {
        return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
    }
}
