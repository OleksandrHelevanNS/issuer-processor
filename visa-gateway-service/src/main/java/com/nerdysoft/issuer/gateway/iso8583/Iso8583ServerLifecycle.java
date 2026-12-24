package com.nerdysoft.issuer.gateway.iso8583;

import com.nerdysoft.issuer.gateway.config.Iso8583Properties;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jpos.core.ConfigurationException;
import org.jpos.core.SimpleConfiguration;
import org.jpos.iso.ISOServer;
import org.jpos.iso.channel.NACChannel;
import org.jpos.iso.packager.ISO87BPackager;
import org.jpos.util.ThreadPool;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class Iso8583ServerLifecycle implements SmartLifecycle {

    private final Iso8583Properties properties;
    private final IsoRequestListener listener;
    private volatile ISOServer server;
    private volatile ThreadPool sessions;
    @Getter
    private volatile int localPort;

    @Override
    public synchronized void start() {
        try {
            ServerSocket socket = new ServerSocket(properties.port());
            localPort = socket.getLocalPort();
            sessions = new ThreadPool(1, properties.maxSessions(), "iso8583-session");
            ISOServer isoServer = new ISOServer(localPort, new NACChannel(new ISO87BPackager(), null), sessions);
            isoServer.setConfiguration(new SimpleConfiguration());
            isoServer.setSocketFactory(port -> socket);
            isoServer.addISORequestListener(listener);
            Thread.ofPlatform().name("iso8583-server").daemon().start(isoServer);
            server = isoServer;
            log.info("ISO8583 server listening on port {}", localPort);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (ConfigurationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public synchronized void stop() {
        if (server == null) {
            return;
        }
        server.shutdown();
        sessions.close();
        server = null;
        log.info("ISO8583 server stopped");
    }

    @Override
    public boolean isRunning() {
        return server != null;
    }
}
