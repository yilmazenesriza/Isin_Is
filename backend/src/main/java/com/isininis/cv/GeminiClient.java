package com.isininis.cv;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

@Component
public class GeminiClient {
    private final String apiKey;
    private final String model;
    private final ObjectMapper mapper;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public GeminiClient(@Value("${isinis.gemini.api-key:}") String apiKey,
                        @Value("${isinis.gemini.model:gemini-3.5-flash-lite}") String model,
                        ObjectMapper mapper) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model == null || model.isBlank() ? "gemini-3.5-flash-lite" : model.trim();
        this.mapper = mapper;
    }

    public boolean configured() {
        return !apiKey.isBlank();
    }

    public String complete(String prompt) {
        if (!configured()) {
            throw new IllegalArgumentException("CV analizi şu an kullanılamıyor.");
        }
        try {
            String body = mapper.writeValueAsString(Map.of(
                    "contents", new Object[]{Map.of("parts", new Object[]{Map.of("text", prompt)})},
                    "generationConfig", Map.of("responseMimeType", "application/json", "temperature", 0.2)
            ));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent"))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalArgumentException("CV analizi tamamlanamadı. Biraz sonra yeniden dene.");
            }
            JsonNode root = mapper.readTree(response.body());
            String text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
            if (text.isBlank()) {
                throw new IllegalArgumentException("CV analizi boş döndü. Biraz sonra yeniden dene.");
            }
            return text;
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("CV analizi tamamlanamadı. Biraz sonra yeniden dene.");
        }
    }
}
