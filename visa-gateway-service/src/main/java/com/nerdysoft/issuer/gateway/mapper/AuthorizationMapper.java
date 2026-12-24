package com.nerdysoft.issuer.gateway.mapper;

import com.nerdysoft.issuer.gateway.dto.AuthorizationRequestDto;
import com.nerdysoft.issuer.gateway.model.CardTransaction;
import com.nerdysoft.issuer.gateway.model.CheckResult;
import com.nerdysoft.issuer.gateway.model.PanToken;
import org.springframework.stereotype.Component;

@Component
public class AuthorizationMapper {

    private static final String ATM_MCC = "6011";

    public AuthorizationRequestDto toRequest(CardTransaction tx, PanToken token, CheckResult cvv) {
        return new AuthorizationRequestDto(tx.mti(), tx.processingCode(), tx.amount(), tx.currency(),
                tx.key().acquirerId(), tx.key().stan(), tx.key().transmittedAt(), tx.rrn(), tx.terminalId(),
                tx.merchantId(), tx.merchantName(), tx.mcc(), tx.country(), token.token(), token.maskedPan(),
                tx.expiry(), channel(tx), cvv, CheckResult.NOT_PRESENT, CheckResult.NOT_PRESENT);
    }

    private String channel(CardTransaction tx) {
        if (ATM_MCC.equals(tx.mcc())) {
            return "ATM";
        }
        String entryMode = tx.posEntryMode() == null ? "" : tx.posEntryMode();
        return entryMode.startsWith("01") || entryMode.startsWith("81") || entryMode.startsWith("10") ? "ECOM" : "POS";
    }
}
