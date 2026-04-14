package com.assignmentparadigms.darija.provider;

public interface TranslationProvider {

    String getProviderName();

    String translate(String text, String sourceLanguage, String targetLanguage);
}

