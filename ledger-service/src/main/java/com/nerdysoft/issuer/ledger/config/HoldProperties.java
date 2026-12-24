package com.nerdysoft.issuer.ledger.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("issuer.holds")
public record HoldProperties(Duration ttl, int expiryBatchSize) {
}
