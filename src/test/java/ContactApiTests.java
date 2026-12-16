import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/** API tests for POST /messages. The public API documents this endpoint as sending mail. */
class ContactApiTests {
    private static final String API_BASE = System.getProperty(
            "apiBaseUrl", "https://api.practicesoftwaretesting.com");
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    @Test
    @DisplayName("API-CT-01 — Valid contact payload is accepted")
    @EnabledIfSystemProperty(named = "runContactPostTest", matches = "true")
    void validContactRequestReturnsSuccess() throws Exception {
        String requestBody = """
                {
                  "name": "QA Automation API",
                  "email": "qa.automation@example.com",
                  "subject": "Automated API test",
                  "message": "This is one automated contact API test message."
                }
                """;

        HttpResponse<String> response = postMessage(requestBody);

        assertEquals(200, response.statusCode(), response.body());
        assertTrue(response.body().matches("(?s).*\\\"id\\\"\\s*:\\s*\\\"[^\\\"]+\\\".*"),
                "Expected the created contact message to have an id, got: " + response.body());
        assertTrue(response.body().contains("\"status\":\"NEW\""),
                "Expected a new message status, got: " + response.body());
        assertTrue(response.body().contains("\"email\":\"qa.automation@example.com\""),
                "Expected response email to match the request, got: " + response.body());
    }

    @Test
    @DisplayName("API-CT-02 — Missing required subject and message are rejected")
    void missingRequiredFieldsAreRejected() throws Exception {
        HttpResponse<String> response = postMessage("{}");

        assertEquals(422, response.statusCode(), response.body());
        assertTrue(response.body().contains("subject") && response.body().contains("message"),
                "Validation response must identify both required fields: " + response.body());
    }

    @Test
    @DisplayName("API-CT-03 — Contact message listing requires authentication")
    void messagesCannotBeListedWithoutAuthentication() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE + "/messages"))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode(), response.body());
    }

    private HttpResponse<String> postMessage(String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE + "/messages"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
