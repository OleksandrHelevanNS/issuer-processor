package com.nerdysoft.issuer.vault.model;

import java.util.UUID;

public record VaultEntry(String pan, UUID token) {

    public String maskedPan() {
        return pan.substring(0, 6) + "*".repeat(pan.length() - 10) + pan.substring(pan.length() - 4);
    }
}
