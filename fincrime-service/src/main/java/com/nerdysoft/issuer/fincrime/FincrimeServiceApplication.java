package com.nerdysoft.issuer.fincrime;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FincrimeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FincrimeServiceApplication.class, args);
    }
}
