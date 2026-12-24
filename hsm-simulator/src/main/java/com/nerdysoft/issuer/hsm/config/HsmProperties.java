package com.nerdysoft.issuer.hsm.config;

import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("issuer.hsm")
public record HsmProperties(Map<String, String> cvv2) {
}
