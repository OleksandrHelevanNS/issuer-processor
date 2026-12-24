package com.nerdysoft.issuer.gateway.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("issuer.services")
public record ServicesProperties(String acquirerId, String tokenVaultUrl, String hsmUrl, String authorizationUrl,
                                 Duration connectTimeout, Duration readTimeout) {
}
