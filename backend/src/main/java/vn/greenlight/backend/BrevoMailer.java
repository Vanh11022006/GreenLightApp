package vn.greenlight.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
class BrevoMailer {
    private static final URI ENDPOINT = URI.create("https://api.brevo.com/v3/smtp/email");
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper json;
    private final String apiKey;
    private final String sender;

    BrevoMailer(ObjectMapper json, @Value("${greenlight.email.brevo-api-key}") String apiKey,
                @Value("${greenlight.email.sender}") String sender) {
        this.json = json;
        this.apiKey = apiKey;
        this.sender = sender;
    }

    boolean configured() {
        return !apiKey.isBlank() && !sender.isBlank();
    }

    void send(String recipient, String subject, String code) {
        try {
            String payload = json.writeValueAsString(Map.of(
                    "sender", Map.of("email", sender, "name", "GreenLight"),
                    "to", List.of(Map.of("email", recipient)),
                    "subject", subject,
                    "textContent", "Mã của bạn là " + code + ". Mã có hiệu lực trong 5 phút và chỉ dùng một lần."
                            + "\nNếu bạn không yêu cầu mã, hãy bỏ qua email này."));
            var request = HttpRequest.newBuilder(ENDPOINT).timeout(Duration.ofSeconds(10))
                    .header("api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload)).build();
            var response = http.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() / 100 != 2) {
                System.getLogger(BrevoMailer.class.getName()).log(System.Logger.Level.WARNING,
                        "Brevo rejected an OTP email with HTTP {0}", response.statusCode());
                throw unavailable();
            }
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw unavailable();
        } catch (IOException error) {
            throw unavailable();
        }
    }

    static ApiFailure unavailable() {
        return new ApiFailure(HttpStatus.SERVICE_UNAVAILABLE, "Chưa thể gửi mã qua email. Vui lòng thử lại sau.");
    }
}
