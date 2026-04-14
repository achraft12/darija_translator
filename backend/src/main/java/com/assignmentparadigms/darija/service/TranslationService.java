package com.assignmentparadigms.darija.service;

import com.assignmentparadigms.darija.config.AppConfig;
import com.assignmentparadigms.darija.dto.TranslationRequest;
import com.assignmentparadigms.darija.dto.TranslationResponse;
import com.assignmentparadigms.darija.exception.ValidationException;
import com.assignmentparadigms.darija.provider.TranslationProvider;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class TranslationService {

    @Inject
    private TranslationProvider translationProvider;

    @Inject
    private AppConfig appConfig;

    public TranslationResponse translate(TranslationRequest request) {
        validate(request);

        String sourceLanguage = normalize(request.getSourceLanguage(), "auto");
        String targetLanguage = normalize(request.getTargetLanguage(), appConfig.getDefaultTargetLanguage());
        ensureDarijaTarget(targetLanguage);

        String translatedText = translationProvider.translate(request.getText().trim(), sourceLanguage, targetLanguage);
        return new TranslationResponse(
                true,
                request.getText().trim(),
                translatedText,
                sourceLanguage,
                targetLanguage,
                translationProvider.getProviderName()
        );
    }

    private void validate(TranslationRequest request) {
        if (request == null) {
            throw new ValidationException("Request body must not be empty.");
        }

        if (request.getText() == null || request.getText().isBlank()) {
            throw new ValidationException("Text must not be empty.");
        }
    }

    private void ensureDarijaTarget(String targetLanguage) {
        String normalizedTarget = targetLanguage.toLowerCase();
        if (!normalizedTarget.equals("darija")
                && !normalizedTarget.equals("moroccan darija")
                && !normalizedTarget.equals("moroccan arabic")) {
            throw new ValidationException("Only Darija translations are supported in this project.");
        }
    }

    private String normalize(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }
}

