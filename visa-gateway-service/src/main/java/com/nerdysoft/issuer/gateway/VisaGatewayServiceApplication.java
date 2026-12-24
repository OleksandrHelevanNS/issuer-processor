package com.nerdysoft.issuer.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class VisaGatewayServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(VisaGatewayServiceApplication.class, args);
    }
}
