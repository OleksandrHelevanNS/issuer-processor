package com.nerdysoft.issuer.authorization.repository;

import com.nerdysoft.issuer.authorization.model.Authorization;
import com.nerdysoft.issuer.authorization.model.AuthorizationRequest;
import com.nerdysoft.issuer.authorization.model.AuthorizationStatus;
import com.nerdysoft.issuer.authorization.model.Channel;
import com.nerdysoft.issuer.authorization.model.Merchant;
import com.nerdysoft.issuer.authorization.model.ResponseCode;
import com.nerdysoft.issuer.authorization.model.TransactionKey;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JdbcAuthorizationRepository implements AuthorizationRepository {

    private static final String COLUMNS = "id, card_id, account_id, pan_token, masked_pan, mti, processing_code, "
            + "amount, currency, stan, transmitted_at, acquirer_id, rrn, terminal_id, merchant_id, merchant_name, "
            + "merchant_country, mcc, channel, approval_code, response_code, decline_reason, status, version";

    private final JdbcClient jdbc;

    @Override
    public Optional<Authorization> findById(UUID id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM card_authorization WHERE id = :id")
                .param("id", id)
                .query(JdbcAuthorizationRepository::map)
                .optional();
    }

    @Override
    public Optional<Authorization> findByKey(TransactionKey key) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM card_authorization"
                        + " WHERE acquirer_id = :acquirerId AND stan = :stan AND transmitted_at = :transmittedAt")
                .param("acquirerId", key.acquirerId())
                .param("stan", key.stan())
                .param("transmittedAt", timestamp(key.transmittedAt()))
                .query(JdbcAuthorizationRepository::map)
                .optional();
    }

    @Override
    public void insert(Authorization a) {
        AuthorizationRequest r = a.getRequest();
        jdbc.sql("INSERT INTO card_authorization (" + COLUMNS + ") VALUES (:id, :cardId, :accountId, :panToken,"
                        + " :maskedPan, :mti, :processingCode, :amount, :currency, :stan, :transmittedAt, :acquirerId,"
                        + " :rrn, :terminalId, :merchantId, :merchantName, :merchantCountry, :mcc, :channel,"
                        + " :approvalCode, :responseCode, :declineReason, :status, :version)")
                .param("id", a.getId())
                .param("cardId", a.getCardId())
                .param("accountId", a.getAccountId())
                .param("panToken", r.panToken())
                .param("maskedPan", r.maskedPan())
                .param("mti", r.mti())
                .param("processingCode", r.processingCode())
                .param("amount", r.amount())
                .param("currency", r.currency())
                .param("stan", r.key().stan())
                .param("transmittedAt", timestamp(r.key().transmittedAt()))
                .param("acquirerId", r.key().acquirerId())
                .param("rrn", r.rrn())
                .param("terminalId", r.merchant().terminalId())
                .param("merchantId", r.merchant().merchantId())
                .param("merchantName", r.merchant().merchantName())
                .param("merchantCountry", r.merchant().country())
                .param("mcc", r.merchant().mcc())
                .param("channel", r.channel() == null ? null : r.channel().name())
                .param("approvalCode", a.getApprovalCode())
                .param("responseCode", a.getResponseCode() == null ? null : a.getResponseCode().getCode())
                .param("declineReason", a.getDeclineReason())
                .param("status", a.getStatus().name())
                .param("version", a.getVersion())
                .update();
    }

    @Override
    public boolean update(Authorization a) {
        return jdbc.sql("UPDATE card_authorization SET card_id = :cardId, account_id = :accountId,"
                        + " approval_code = :approvalCode, response_code = :responseCode,"
                        + " decline_reason = :declineReason, status = :status, version = version + 1,"
                        + " updated_at = now() WHERE id = :id AND version = :version")
                .param("cardId", a.getCardId())
                .param("accountId", a.getAccountId())
                .param("approvalCode", a.getApprovalCode())
                .param("responseCode", a.getResponseCode() == null ? null : a.getResponseCode().getCode())
                .param("declineReason", a.getDeclineReason())
                .param("status", a.getStatus().name())
                .param("id", a.getId())
                .param("version", a.getVersion())
                .update() == 1;
    }

    private static Authorization map(ResultSet rs, int row) throws SQLException {
        TransactionKey key = new TransactionKey(rs.getString("acquirer_id"), rs.getString("stan"),
                rs.getObject("transmitted_at", OffsetDateTime.class).toInstant());
        Merchant merchant = new Merchant(rs.getString("terminal_id"), rs.getString("merchant_id"),
                rs.getString("merchant_name"), rs.getString("mcc"), rs.getString("merchant_country"));
        String channel = rs.getString("channel");
        AuthorizationRequest request = new AuthorizationRequest(rs.getString("mti"), rs.getString("processing_code"),
                rs.getLong("amount"), rs.getString("currency"), key, rs.getString("rrn"), merchant,
                rs.getObject("pan_token", UUID.class), rs.getString("masked_pan"), null,
                channel == null ? null : Channel.valueOf(channel), null);
        String responseCode = rs.getString("response_code");
        return new Authorization(rs.getObject("id", UUID.class), request, rs.getObject("card_id", UUID.class),
                rs.getObject("account_id", UUID.class), AuthorizationStatus.valueOf(rs.getString("status")),
                responseCode == null ? null : ResponseCode.of(responseCode), rs.getString("approval_code"),
                rs.getString("decline_reason"), rs.getLong("version"));
    }

    private static OffsetDateTime timestamp(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
