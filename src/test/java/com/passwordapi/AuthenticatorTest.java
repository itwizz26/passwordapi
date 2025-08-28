package com.passwordapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.FileWriter;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

class AuthenticatorTest extends BaseApiTest {

    private File dictFile;

    @BeforeEach
    void setUp() throws Exception {
        // Stub authentication API responses
        stubFor(post(urlEqualTo("/authenticate"))
                .withBasicAuth("John", "wrongpass")
                .willReturn(aResponse().withStatus(401)));

        stubFor(post(urlEqualTo("/authenticate"))
                .withBasicAuth("John", "secret")
                .willReturn(aResponse().withStatus(200)));

        // Create temporary dictionary file
        dictFile = File.createTempFile("dict", ".txt");
        try (FileWriter fw = new FileWriter(dictFile)) {
            fw.write("wrongpass\nsecret\n");
        }
    }

    @Test
    void testTryPasswords() throws Exception {
        int port = Integer.parseInt(System.getProperty("wiremock.port"));
        String baseUrl = "http://localhost:" + port + "/authenticate";

        Authenticator auth = new Authenticator(baseUrl, "John");
        String found = auth.tryPasswords(dictFile);

        assertEquals("secret", found);
    }
}
