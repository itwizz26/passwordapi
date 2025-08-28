package com.passwordapi;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import static com.github.tomakehurst.wiremock.client.WireMock.configureFor;

public abstract class BaseApiTest {

    protected static WireMockServer wireMockServer;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(0); // Auto-assign port
        wireMockServer.start();
        configureFor("localhost", wireMockServer.port());
        System.setProperty("wiremock.port", String.valueOf(wireMockServer.port()));
    }

    @AfterAll
    static void stopWireMock() {
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }
}
