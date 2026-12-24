package com.nerdysoft.issuer.authorization;

import com.nerdysoft.issuer.authorization.model.AuthorizationRequest;
import com.nerdysoft.issuer.authorization.model.Channel;
import com.nerdysoft.issuer.authorization.model.CheckResult;
import com.nerdysoft.issuer.authorization.model.Merchant;
import com.nerdysoft.issuer.authorization.model.SecurityChecks;
import com.nerdysoft.issuer.authorization.model.TransactionKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class TestData {

    private TestData() {
    }

    public static AuthorizationRequest request(CheckResult cvv) {
        TransactionKey key = new TransactionKey("400001",
                "%06d".formatted(ThreadLocalRandom.current().nextInt(1_000_000)),
                Instant.now().truncatedTo(ChronoUnit.SECONDS));
        return new AuthorizationRequest("0100", "000000", 2_500, "980", key, "123456789012",
                new Merchant("T0000001", "M00000000000001", "Silpo Kyiv", "5411", "804"), UUID.randomUUID(),
                "411111******1111", "2812", Channel.ECOM,
                new SecurityChecks(cvv, CheckResult.NOT_PRESENT, CheckResult.NOT_PRESENT));
    }
}
