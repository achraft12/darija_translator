package com.assignmentparadigms.darija.config;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AppConfig {

    public String getGeminiApiKey() {
        return getRequired("GEMINI_API_KEY");
    }

    public String getGeminiModel() {
        return getOptional("GEMINI_MODEL", "gemini-2.0-flash-lite");
    }

    public String getGeminiApiBaseUrl() {
        return getOptional("GEMINI_API_BASE_URL", "https://generativelanguage.googleapis.com/v1beta");
    }

    public String getBasicAuthUsername() {
        return getOptional("TRANSLATOR_BASIC_AUTH_USERNAME", "translator");
    }

    public String getBasicAuthPassword() {
        return getOptional("TRANSLATOR_BASIC_AUTH_PASSWORD", "translator123");
    }

    public String getAllowedOrigin() {
        return getOptional("TRANSLATOR_ALLOWED_ORIGIN", "*");
    }

    public String getDefaultTargetLanguage() {
        return getOptional("TRANSLATOR_DEFAULT_TARGET_LANGUAGE", "darija");
    }

    private String getRequired(String key) {
        String value = getOptional(key, null);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(key + " environment variable is required.");
        }
        return value;
    }

    private String getOptional(String key, String fallback) {
        String envValue = System.getenv(key);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }

        String propertyValue = System.getProperty(key);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue.trim();
        }

        return fallback;
    }
}

