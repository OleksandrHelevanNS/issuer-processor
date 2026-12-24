package com.nerdysoft.issuer.authorization.config;

import com.nerdysoft.issuer.authorization.client.CardClient;
import com.nerdysoft.issuer.authorization.client.FincrimeClient;
import com.nerdysoft.issuer.authorization.client.HttpCardClient;
import com.nerdysoft.issuer.authorization.client.HttpFincrimeClient;
import com.nerdysoft.issuer.authorization.client.HttpLedgerClient;
import com.nerdysoft.issuer.authorization.client.LedgerClient;
import java.security.SecureRandom;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ServicesProperties.class)
public class AuthorizationConfiguration {

    @Bean
    CardClient cardClient(ServicesProperties properties) {
        return new HttpCardClient(restClient(properties.cardUrl(), properties));
    }

    @Bean
    FincrimeClient fincrimeClient(ServicesProperties properties) {
        return new HttpFincrimeClient(restClient(properties.fincrimeUrl(), properties));
    }

    @Bean
    LedgerClient ledgerClient(ServicesProperties properties) {
        return new HttpLedgerClient(restClient(properties.ledgerUrl(), properties));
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
