package com.passwordapi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.FileWriter;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.junit.jupiter.api.Assertions.*;

class UploaderTest extends BaseApiTest {

    @BeforeEach
    void setUp() {
        // Setup scenario for rate limiting
        stubFor(post(urlEqualTo("/upload"))
                .inScenario("RateLimit")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(200).withBody("Uploaded"))
                .willSetStateTo("RateLimited"));

        stubFor(post(urlEqualTo("/upload"))
                .inScenario("RateLimit")
                .whenScenarioStateIs("RateLimited")
                .willReturn(aResponse().withStatus(429).withBody("Rate limit exceeded")));
    }

    @Test
    void testUploadWithRateLimit() throws Exception {
        int port = Integer.parseInt(System.getProperty("wiremock.port"));
        String uploadUrl = "http://localhost:" + port + "/upload";

        File zip = File.createTempFile("submission", ".zip");
        try (FileWriter fw = new FileWriter(zip)) {
            fw.write("fakezipcontent");
        }

        Uploader uploader = new Uploader();

        // First upload should succeed
        uploader.upload(uploadUrl, zip);

        // Second upload should fail with 429
        Exception ex = assertThrows(Exception.class, () -> uploader.upload(uploadUrl, zip));
        assertTrue(ex.getMessage().contains("429"));
    }
}
