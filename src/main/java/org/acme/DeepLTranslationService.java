package org.acme;

import com.deepl.api.*;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

@ApplicationScoped
public class DeepLTranslationService {

    private static final Logger LOG = Logger.getLogger(DeepLTranslationService.class);

    @ConfigProperty(name = "deepl.api.key")
    String apiKey;

    @ConfigProperty(name = "deepl.server.url", defaultValue = "https://api-free.deepl.com")
    String serverUrl;

    private Translator translator;

    /**
     * Get or create the DeepL Translator instance
     */
    private Translator getTranslator() {
        if (translator == null) {
            if (apiKey == null || apiKey.trim().isEmpty()) {
                throw new IllegalStateException("DeepL API key not configured");
            }

            // Create translator with API key only (server URL is determined by API key type)
            // Free API keys automatically use api-free.deepl.com
            // Pro API keys automatically use api.deepl.com
            translator = new Translator(apiKey);
            LOG.infof("DeepL Translator initialized (configured server URL: %s)", serverUrl);
        }
        return translator;
    }

    /**
     * Translate Japanese text to English using DeepL API
     * 
     * @param japaneseText The Japanese text to translate
     * @return The translated English text
     * @throws IllegalArgumentException if text is null or empty
     * @throws RuntimeException if translation fails
     */
    public String translate(String japaneseText) {
        if (japaneseText == null || japaneseText.trim().isEmpty()) {
            throw new IllegalArgumentException("Text parameter is required");
        }

        try {
            LOG.debugf("Translating text with DeepL: %s", japaneseText);

            Translator deepl = getTranslator();
            
            // Translate from Japanese to English
            TextResult result = deepl.translateText(
                japaneseText,
                "ja",  // source language: Japanese
                "en-US"  // target language: English (US)
            );

            String translatedText = result.getText();
            
            if (translatedText == null || translatedText.trim().isEmpty()) {
                throw new RuntimeException("DeepL translation failed: Empty translation returned");
            }

            translatedText = translatedText.trim();
            LOG.debugf("Translation result: %s", translatedText);
            
            return translatedText;

        } catch (DeepLException e) {
            LOG.errorf("DeepL API error: %s", e.getMessage());
            throw new RuntimeException("DeepL translation failed: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.error("DeepL translation interrupted", e);
            throw new RuntimeException("DeepL translation interrupted", e);
        } catch (Exception e) {
            LOG.error("DeepL translation error", e);
            throw new RuntimeException("DeepL translation failed: " + e.getMessage(), e);
        }
    }

    /**
     * Get usage information from DeepL API
     * Useful for monitoring API quota
     */
    public Usage getUsage() {
        try {
            return getTranslator().getUsage();
        } catch (DeepLException | InterruptedException e) {
            LOG.error("Failed to get DeepL usage information", e);
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return null;
        }
    }
}

// Made with Bob
