package com.nerdysoft.issuer.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("issuer.iso8583")
public record Iso8583Properties(int port, int maxSessions) {
}
