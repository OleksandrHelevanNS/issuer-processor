package com.nerdysoft.issuer.authorization.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("issuer.services")
public record ServicesProperties(String cardUrl, String fincrimeUrl, String ledgerUrl, Duration connectTimeout,
                                 Duration readTimeout) {
}
