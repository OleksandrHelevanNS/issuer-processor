package com.nerdysoft.issuer.authorization.model;

public record SecurityChecks(CheckResult cvv, CheckResult pin, CheckResult arqc) {

    public SecurityChecks {
        cvv = cvv == null ? CheckResult.NOT_PRESENT : cvv;
        pin = pin == null ? CheckResult.NOT_PRESENT : pin;
        arqc = arqc == null ? CheckResult.NOT_PRESENT : arqc;
    }

    public boolean anyUnavailable() {
        return cvv == CheckResult.UNAVAILABLE || pin == CheckResult.UNAVAILABLE || arqc == CheckResult.UNAVAILABLE;
    }
}
