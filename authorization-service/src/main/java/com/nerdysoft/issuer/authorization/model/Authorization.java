package com.nerdysoft.issuer.authorization.model;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Authorization {

    private final UUID id;
    private final AuthorizationRequest request;
    private UUID cardId;
    private UUID accountId;
    private AuthorizationStatus status;
    private ResponseCode responseCode;
    private String approvalCode;
    private String declineReason;
    private final long version;

    public static Authorization start(AuthorizationRequest request) {
        return new Authorization(UUID.randomUUID(), request, null, null, AuthorizationStatus.PENDING, null, null,
                null, 0);
    }

    public void attachCard(UUID cardId, UUID accountId) {
        this.cardId = cardId;
        this.accountId = accountId;
    }

    public void approve(String approvalCode) {
        requireStatus(AuthorizationStatus.PENDING);
        this.status = AuthorizationStatus.APPROVED;
        this.responseCode = ResponseCode.APPROVED;
        this.approvalCode = approvalCode;
    }

    public void decline(ResponseCode responseCode, String reason) {
        requireStatus(AuthorizationStatus.PENDING);
        this.status = AuthorizationStatus.DECLINED;
        this.responseCode = responseCode;
        this.declineReason = reason;
    }

    public void reverse() {
        if (status != AuthorizationStatus.APPROVED && status != AuthorizationStatus.PENDING) {
            throw new IllegalStateException("Only approved or pending authorization can be reversed: " + status);
        }
        this.status = AuthorizationStatus.REVERSED;
    }

    public boolean holdsMoney() {
        return status == AuthorizationStatus.APPROVED || status == AuthorizationStatus.PENDING;
    }

    private void requireStatus(AuthorizationStatus expected) {
        if (status != expected) {
            throw new IllegalStateException("Authorization " + id + " is " + status + ", expected " + expected);
        }
    }
}
