package com.nerdysoft.issuer.gateway.model;

import java.util.UUID;

public record PanToken(UUID token, String maskedPan) {
}
