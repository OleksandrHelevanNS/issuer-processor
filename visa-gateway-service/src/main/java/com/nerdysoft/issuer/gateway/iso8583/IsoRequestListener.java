package com.nerdysoft.issuer.gateway.iso8583;

import com.nerdysoft.issuer.gateway.model.GatewayResponse;
import com.nerdysoft.issuer.gateway.service.GatewayService;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISORequestListener;
import org.jpos.iso.ISOSource;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class IsoRequestListener implements ISORequestListener {

    private final GatewayService gateway;
    private final IsoMessageMapper mapper;

    @Override
    public boolean process(ISOSource source, ISOMsg request) {
        try {
            source.send(mapper.toResponse(request, handle(request)));
        } catch (ISOException | IOException e) {
            log.warn("ISO8583 response not sent: {}", e.getMessage());
        }
        return true;
    }

    private GatewayResponse handle(ISOMsg request) {
        try {
            return switch (request.getMTI()) {
                case "0100" -> gateway.authorize(mapper.toTransaction(request));
                case "0400", "0420" -> gateway.reverse(mapper.toOriginalKey(request));
                default -> GatewayResponse.of(GatewayResponse.FORMAT_ERROR);
            };
        } catch (ISOException | IllegalArgumentException e) {
            log.warn("ISO8583 message rejected: {}", e.getMessage());
            return GatewayResponse.of(GatewayResponse.FORMAT_ERROR);
        }
    }
}
