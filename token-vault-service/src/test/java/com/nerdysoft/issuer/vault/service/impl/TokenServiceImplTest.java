package com.nerdysoft.issuer.vault.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import com.nerdysoft.issuer.vault.config.VaultProperties;
import com.nerdysoft.issuer.vault.model.VaultEntry;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TokenServiceImplTest {

    private static final UUID TOKEN = UUID.randomUUID();

    private final TokenServiceImpl service = new TokenServiceImpl(
            new VaultProperties(List.of(new VaultEntry("4111111111111111", TOKEN))));

    @Test
    void returnsTokenAndMaskedPanForKnownPan() {
        assertThat(service.tokenize("4111111111111111")).hasValueSatisfying(response -> {
            assertThat(response.panToken()).isEqualTo(TOKEN);
            assertThat(response.maskedPan()).isEqualTo("411111******1111");
        });
    }

    @Test
    void unknownPanHasNoToken() {
        assertThat(service.tokenize("4242424242424242")).isEmpty();
    }
}
