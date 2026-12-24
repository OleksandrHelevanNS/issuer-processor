package com.nerdysoft.issuer.gateway.iso8583;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nerdysoft.issuer.gateway.model.CardTransaction;
import com.nerdysoft.issuer.gateway.model.GatewayResponse;
import com.nerdysoft.issuer.gateway.model.TransactionKey;
import com.nerdysoft.issuer.gateway.service.GatewayService;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.channel.NACChannel;
import org.jpos.iso.packager.ISO87BPackager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = "issuer.iso8583.port=0")
class Iso8583ServerIT {

    @Autowired
    private Iso8583ServerLifecycle server;

    @MockitoBean
    private GatewayService gateway;

    private NACChannel channel;

    @BeforeEach
    void connect() throws Exception {
        channel = new NACChannel("localhost", server.getLocalPort(), new ISO87BPackager(), null);
        channel.connect();
    }

    @AfterEach
    void disconnect() throws Exception {
        channel.disconnect();
    }

    @Test
    void authorizationRequestGetsApprovalCodeAndResponseCode() throws Exception {
        when(gateway.authorize(any())).thenReturn(new GatewayResponse("00", "654321", UUID.randomUUID()));

        ISOMsg response = exchange(authorizationRequest());

        ArgumentCaptor<CardTransaction> received = ArgumentCaptor.forClass(CardTransaction.class);
        verify(gateway).authorize(received.capture());
        assertThat(response.getMTI()).isEqualTo("0110");
        assertThat(response.getString(39)).isEqualTo("00");
        assertThat(response.getString(38)).isEqualTo("654321");
        assertThat(response.hasField(48)).isFalse();
        assertThat(received.getValue().amount()).isEqualTo(2_500);
        assertThat(received.getValue().cvv2()).isEqualTo("123");
        assertThat(received.getValue().merchantName()).isEqualTo("SILPO");
        assertThat(received.getValue().key().transmittedAt()).isEqualTo(transmitted());
    }

    @Test
    void reversalPointsToTheOriginalTransaction() throws Exception {
        when(gateway.reverse(any())).thenReturn(GatewayResponse.of("00"));
        ISOMsg reversal = authorizationRequest();
        reversal.setMTI("0400");
        reversal.set(11, "000124");
        reversal.set(90, "0100" + "000123" + "1224100000" + "00000400001" + "00000000000");

        ISOMsg response = exchange(reversal);

        assertThat(response.getMTI()).isEqualTo("0410");
        assertThat(response.getString(39)).isEqualTo("00");
        verify(gateway).reverse(new TransactionKey("400001", "000123", transmitted()));
    }

    @Test
    void messageWithoutAmountIsFormatError() throws Exception {
        ISOMsg request = authorizationRequest();
        request.unset(4);

        assertThat(exchange(request).getString(39)).isEqualTo("30");
    }

    private ISOMsg exchange(ISOMsg request) throws Exception {
        channel.send(request);
        return channel.receive();
    }

    private static ISOMsg authorizationRequest() throws Exception {
        ISOMsg m = new ISOMsg("0100");
        m.set(2, "4111111111111111");
        m.set(3, "000000");
        m.set(4, "000000002500");
        m.set(7, "1224100000");
        m.set(11, "000123");
        m.set(14, "2812");
        m.set(18, "5411");
        m.set(19, "804");
        m.set(22, "010");
        m.set(32, "400001");
        m.set(37, "123456789012");
        m.set(41, "T0000001");
        m.set(42, "M00000000000001");
        m.set(43, "SILPO                    KYIV         UA");
        m.set(48, "123");
        m.set(49, "980");
        return m;
    }

    private static Instant transmitted() {
        int year = LocalDate.now(ZoneOffset.UTC).getYear();
        Instant candidate = Instant.parse(year + "-12-24T10:00:00Z");
        return candidate.isAfter(Instant.now().plusSeconds(86_400))
                ? Instant.parse((year - 1) + "-12-24T10:00:00Z") : candidate;
    }
}
