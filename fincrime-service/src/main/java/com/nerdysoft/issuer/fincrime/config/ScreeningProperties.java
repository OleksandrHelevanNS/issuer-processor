package com.nerdysoft.issuer.fincrime.config;

import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("issuer.screening")
public record ScreeningProperties(long maxAmount, Set<String> blockedMccs, Set<String> blockedCountries) {
}
