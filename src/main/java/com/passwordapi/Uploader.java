package com.passwordapi;

import java.io.File;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;

/**
 * Handles uploading the prepared ZIP file to the recruitment upload endpoint.
 *
 * <p>
 * The endpoint is rate-limited:
 * <ul>
 *   <li>Only 1 successful submission every 5 minutes</li>
 *   <li>Exceeding the limit results in HTTP 429 with a retry delay</li>
 *   <li>Each extra request beyond the limit adds a 15-minute penalty</li>
 * </ul>
 * </p>
 *
 * <h3>Usage Example</h3>
 * <pre>{@code
 * new Uploader().upload("http://recruitment.warpdevelopment.co.za/api/upload/your-temp-url/", new File("submission.zip"));
 * }</pre>
 *
 * @author itwizz
 * @version 1.2.0
 */
public class Uploader {

    // === CONFIGURATION ===
    private static final String NAME = "Daniel";
    private static final String SURNAME = "Mathebula";
    private static final String EMAIL = "itwizz26@gmail.com";

    /**
     * Uploads the given ZIP file to the target endpoint.
     * Retries according to the rate-limit policy if HTTP 429 is received.
     *
     * @param uploadUrl The temporary upload endpoint URL
     * @param zipFile   The ZIP file to upload
     * @throws Exception if an unrecoverable I/O or network error occurs
     */
    public void upload(String uploadUrl, File zipFile) throws Exception {
        byte[] fileBytes = Files.readAllBytes(zipFile.toPath());
        String base64Data = Base64.getEncoder().encodeToString(fileBytes);

        while (true) {
            URL url = URI.create(uploadUrl).toURL();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            // Build JSON with correct field names
            String payload = String.format(
                "{\"Data\":\"%s\",\"Name\":\"%s\",\"Surname\":\"%s\",\"Email\":\"%s\"}",
                base64Data, NAME, SURNAME, EMAIL
            );

            try (OutputStream os = connection.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            int status = connection.getResponseCode();
            if (status == 200) {
                System.out.println("Submission uploaded successfully!");
                break;
            } else if (status == 429) {
                String retryAfter = connection.getHeaderField("Retry-After");
                int waitSeconds = retryAfter != null ? Integer.parseInt(retryAfter) : 300;
                System.out.println("Rate limited. Retrying in " + waitSeconds + " seconds...");
                Thread.sleep(waitSeconds * 1000L);
            } else {
                throw new RuntimeException("Upload failed with status code: " + status);
            }
        }
    }
}
