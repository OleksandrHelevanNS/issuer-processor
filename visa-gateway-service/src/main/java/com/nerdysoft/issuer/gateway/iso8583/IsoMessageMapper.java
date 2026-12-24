package com.nerdysoft.issuer.gateway.iso8583;

import com.nerdysoft.issuer.gateway.model.CardTransaction;
import com.nerdysoft.issuer.gateway.model.GatewayResponse;
import com.nerdysoft.issuer.gateway.model.TransactionKey;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IsoMessageMapper {

    private static final DateTimeFormatter TRANSMISSION = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final int MERCHANT_NAME_LENGTH = 25;

    private final Clock clock;

    public CardTransaction toTransaction(ISOMsg m) throws ISOException {
        String location = m.getString(43);
        String name = location == null ? null : location.substring(0, Math.min(MERCHANT_NAME_LENGTH, location.length())).trim();
        return new CardTransaction(m.getMTI(), m.getString(3), m.getString(2), m.getString(14), m.getString(48),
                Long.parseLong(required(m, 4)), m.getString(49), key(m.getString(32), m.getString(11), m.getString(7)),
                m.getString(37), m.getString(41), m.getString(42), name, m.getString(18), m.getString(19),
                m.getString(22));
    }

    public TransactionKey toOriginalKey(ISOMsg m) {
        String original = m.getString(90);
        if (original == null || original.length() < 31) {
            return key(m.getString(32), m.getString(11), m.getString(7));
        }
        String acquirer = original.substring(20, 31).replaceFirst("^0+(?=.)", "");
        return key(acquirer, original.substring(4, 10), original.substring(10, 20));
    }

    public ISOMsg toResponse(ISOMsg request, GatewayResponse response) throws ISOException {
        ISOMsg reply = (ISOMsg) request.clone();
        reply.setResponseMTI();
        reply.unset(new int[] {14, 22, 48, 52, 55, 90});
        reply.set(39, response.responseCode());
        if (response.approvalCode() != null) {
            reply.set(38, response.approvalCode());
        }
        return reply;
    }

    private TransactionKey key(String acquirerId, String stan, String transmission) {
        if (acquirerId == null || stan == null || transmission == null || transmission.length() != 10) {
            throw new IllegalArgumentException("Fields 7, 11 and 32 are required");
        }
        return new TransactionKey(acquirerId, stan, transmittedAt(transmission));
    }

    private Instant transmittedAt(String mmddhhmmss) {
        Instant now = clock.instant();
        int year = now.atOffset(ZoneOffset.UTC).getYear();
        Instant candidate = LocalDateTime.parse(year + mmddhhmmss, TRANSMISSION).toInstant(ZoneOffset.UTC);
        return candidate.isAfter(now.plus(1, ChronoUnit.DAYS))
                ? LocalDateTime.parse((year - 1) + mmddhhmmss, TRANSMISSION).toInstant(ZoneOffset.UTC)
                : candidate;
    }

    private String required(ISOMsg m, int field) {
        String value = m.getString(field);
        if (value == null) {
            throw new IllegalArgumentException("Field " + field + " is required");
        }
        return value;
    }
}
