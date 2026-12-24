package com.nerdysoft.issuer.card.config;

import com.nerdysoft.issuer.card.model.Card;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("issuer")
public record CardProperties(List<Card> cards) {
}
