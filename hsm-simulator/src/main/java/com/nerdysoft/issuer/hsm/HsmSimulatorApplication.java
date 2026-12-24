package com.nerdysoft.issuer.hsm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class HsmSimulatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(HsmSimulatorApplication.class, args);
    }
}
