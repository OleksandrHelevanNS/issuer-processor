package com.nerdysoft.issuer.authorization.mapper;

import com.nerdysoft.issuer.authorization.dto.AuthorizationRequestDto;
import com.nerdysoft.issuer.authorization.dto.AuthorizationResponseDto;
import com.nerdysoft.issuer.authorization.dto.ReversalRequestDto;
import com.nerdysoft.issuer.authorization.model.AuthorizationRequest;
import com.nerdysoft.issuer.authorization.model.AuthorizationResult;
import com.nerdysoft.issuer.authorization.model.Merchant;
import com.nerdysoft.issuer.authorization.model.SecurityChecks;
import com.nerdysoft.issuer.authorization.model.TransactionKey;
import org.springframework.stereotype.Component;

@Component
public class AuthorizationMapper {

    public AuthorizationRequest toModel(AuthorizationRequestDto dto) {
        return new AuthorizationRequest(dto.mti(), dto.processingCode(), dto.amount(), dto.currency(),
                new TransactionKey(dto.acquirerId(), dto.stan(), dto.transmittedAt()), dto.rrn(),
                new Merchant(dto.terminalId(), dto.merchantId(), dto.merchantName(), dto.mcc(), dto.country()),
                dto.panToken(), dto.maskedPan(), dto.expiry(), dto.channel(),
                new SecurityChecks(dto.cvv(), dto.pin(), dto.arqc()));
    }

    public TransactionKey toKey(ReversalRequestDto dto) {
        return new TransactionKey(dto.acquirerId(), dto.stan(), dto.transmittedAt());
    }

    public AuthorizationResponseDto toResponse(AuthorizationResult result) {
        return new AuthorizationResponseDto(result.authorizationId(),
                result.status() == null ? null : result.status().name(), result.responseCode().getCode(),
                result.approvalCode(), result.declineReason());
    }
}
