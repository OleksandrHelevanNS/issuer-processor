package com.nerdysoft.issuer.gateway.config;

import com.nerdysoft.issuer.gateway.client.AuthorizationClient;
import com.nerdysoft.issuer.gateway.client.HsmClient;
import com.nerdysoft.issuer.gateway.client.HttpAuthorizationClient;
import com.nerdysoft.issuer.gateway.client.HttpHsmClient;
import com.nerdysoft.issuer.gateway.client.HttpTokenVaultClient;
import com.nerdysoft.issuer.gateway.client.TokenVaultClient;
import java.security.SecureRandom;
import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({ServicesProperties.class, Iso8583Properties.class})
public class GatewayConfiguration {

    @Bean
    TokenVaultClient tokenVaultClient(ServicesProperties properties) {
        return new HttpTokenVaultClient(restClient(properties.tokenVaultUrl(), properties));
    }

    @Bean
    HsmClient hsmClient(ServicesProperties properties) {
        return new HttpHsmClient(restClient(properties.hsmUrl(), properties));
    }

    @Bean
    AuthorizationClient authorizationClient(ServicesProperties properties) {
        return new HttpAuthorizationClient(restClient(properties.authorizationUrl(), properties));
    }

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    SecureRandom secureRandom() {
        return new SecureRandom();
    }

    private RestClient restClient(String baseUrl, ServicesProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.connectTimeout());
        requestFactory.setReadTimeout(properties.readTimeout());
        return RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }
}
