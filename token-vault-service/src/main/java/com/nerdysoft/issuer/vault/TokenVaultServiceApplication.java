package com.nerdysoft.issuer.vault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TokenVaultServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TokenVaultServiceApplication.class, args);
    }
}
