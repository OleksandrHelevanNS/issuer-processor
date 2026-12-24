package com.nerdysoft.issuer.vault.config;

import com.nerdysoft.issuer.vault.model.VaultEntry;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("issuer.vault")
public record VaultProperties(List<VaultEntry> entries) {
}
