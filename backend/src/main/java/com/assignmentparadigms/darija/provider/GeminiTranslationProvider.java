package com.assignmentparadigms.darija.provider;

import com.assignmentparadigms.darija.config.AppConfig;
import com.assignmentparadigms.darija.exception.ProviderException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;

import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@ApplicationScoped
public class GeminiTranslationProvider implements TranslationProvider {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    @Inject
    private AppConfig appConfig;

    @Override
    public String getProviderName() {
        return "gemini";
    }

    @Override
    public String translate(String text, String sourceLanguage, String targetLanguage) {
        try {
            String prompt = buildPrompt(text, sourceLanguage, targetLanguage);
            JsonObject payload = Json.createObjectBuilder()
                    .add("contents", Json.createArrayBuilder()
                            .add(Json.createObjectBuilder()
                                    .add("role", "user")
                                    .add("parts", Json.createArrayBuilder()
                                            .add(Json.createObjectBuilder()
                                                    .add("text", prompt)))))
                    .add("generationConfig", Json.createObjectBuilder()
                            .add("temperature", 0.2)
                            .add("maxOutputTokens", 120))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(buildEndpoint()))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return extractTranslation(response.body());
            }

            throw mapProviderError(response.statusCode(), response.body());
        } catch (ProviderException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ProviderException(502, "Translation provider error",
                    "Gemini translation failed: " + exception.getMessage());
        }
    }

    private String buildEndpoint() {
        return appConfig.getGeminiApiBaseUrl()
                + "/models/"
                + URLEncoder.encode(appConfig.getGeminiModel(), StandardCharsets.UTF_8)
                + ":generateContent?key="
                + URLEncoder.encode(appConfig.getGeminiApiKey(), StandardCharsets.UTF_8);
    }

    private String buildPrompt(String text, String sourceLanguage, String targetLanguage) {
        return """
                Translate the text below into natural Moroccan Darija.
                Rules:
                - Produce authentic Moroccan Darija, not Modern Standard Arabic.
                - Prefer clear Latin transliteration unless Arabic script is clearly more suitable.
                - Keep the meaning and tone natural.
                - Return only the translated text with no explanation.

                Source language: %s
                Target language: %s
                Text: %s
                """.formatted(sourceLanguage, targetLanguage, text);
    }

    private String extractTranslation(String responseBody) {
        try (JsonReader jsonReader = Json.createReader(new StringReader(responseBody))) {
            JsonObject root = jsonReader.readObject();
            JsonArray candidates = root.getJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new ProviderException(502, "Translation provider error", "Gemini returned no translation candidates.");
            }

            JsonObject firstCandidate = candidates.getJsonObject(0);
            JsonObject content = firstCandidate.getJsonObject("content");
            JsonArray parts = content.getJsonArray("parts");
            if (parts == null || parts.isEmpty()) {
                throw new ProviderException(502, "Translation provider error", "Gemini returned an empty translation response.");
            }

            String translatedText = parts.getJsonObject(0).getString("text", "").trim();
            if (translatedText.isBlank()) {
                throw new ProviderException(502, "Translation provider error", "Gemini returned a blank translation.");
            }
            return translatedText;
        }
    }

    private ProviderException mapProviderError(int statusCode, String responseBody) {
        String providerMessage = extractProviderErrorMessage(responseBody);

        return switch (statusCode) {
            case 400 -> new ProviderException(502, "Gemini request rejected",
                    providerMessage != null ? providerMessage : "Gemini rejected the translation request.");
            case 401, 403 -> new ProviderException(502, "Gemini authentication failed",
                    providerMessage != null ? providerMessage : "Check GEMINI_API_KEY and Google AI Studio access.");
            case 429 -> new ProviderException(503, "Gemini quota exceeded",
                    providerMessage != null ? providerMessage : "The Gemini free-tier limit has been reached. Try again later.");
            default -> new ProviderException(502, "Gemini provider error",
                    providerMessage != null ? providerMessage : "Gemini returned an unexpected error.");
        };
    }

    private String extractProviderErrorMessage(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return null;
        }

        try (JsonReader jsonReader = Json.createReader(new StringReader(responseBody))) {
            JsonObject root = jsonReader.readObject();
            JsonObject errorObject = root.getJsonObject("error");
            if (errorObject == null) {
                return null;
            }
            return errorObject.getString("message", null);
        } catch (Exception ignored) {
            return null;
        }
    }
}
