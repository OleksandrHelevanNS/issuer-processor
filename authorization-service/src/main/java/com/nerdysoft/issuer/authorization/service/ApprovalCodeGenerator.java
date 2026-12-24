package com.nerdysoft.issuer.authorization.service;

import java.security.SecureRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApprovalCodeGenerator {

    private final SecureRandom random;

    public String next() {
        return "%06d".formatted(random.nextInt(1_000_000));
    }
}
