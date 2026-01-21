package org.acme;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class GoogleTranslationService {

    private static final Logger LOG = Logger.getLogger(GoogleTranslationService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @ConfigProperty(name = "google.api.key")
    String apiKey;

    @ConfigProperty(name = "google.model", defaultValue = "gemini-1.5-flash")
    String model;

    public String translate(String japaneseText) {
        if (japaneseText == null || japaneseText.trim().isEmpty()) {
            throw new IllegalArgumentException("Text parameter is required");
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("API key not configured");
        }

        // Validate UTF-8 encoding
        String validatedText = validateAndNormalizeText(japaneseText);
        LOG.debugf("Translating text with Google AI: %s", validatedText);

        Client client = ClientBuilder.newClient();
        try {
            // Build the prompt for translation
            String prompt = "Translate the following Japanese text to English. " +
                "Provide only the English translation without any explanations or additional text.\n\n" +
                "Japanese text: " + validatedText + "\n\n" +
                "English translation:";

            // Build request body using Jackson ObjectMapper for proper JSON serialization
            ObjectNode requestBody = objectMapper.createObjectNode();
            ArrayNode contentsArray = requestBody.putArray("contents");
            ObjectNode contentObject = contentsArray.addObject();
            ArrayNode partsArray = contentObject.putArray("parts");
            ObjectNode partObject = partsArray.addObject();
            partObject.put("text", prompt);

            String jsonPayload = objectMapper.writeValueAsString(requestBody);
            LOG.debugf("Request JSON payload: %s", jsonPayload);

            String apiUrl = String.format(
                "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s",
                model, apiKey
            );

            Response response = client.target(apiUrl)
                    .request(MediaType.APPLICATION_JSON)
                    .acceptEncoding("UTF-8")
                    .post(Entity.entity(jsonPayload, MediaType.APPLICATION_JSON + "; charset=UTF-8"));

            if (response.getStatus() != 200) {
                String errorBody = response.readEntity(String.class);
                LOG.errorf("Google AI API error: status=%d, body=%s", response.getStatus(), errorBody);
                throw new RuntimeException("Google translation failed: HTTP " + response.getStatus());
            }

            String responseBody = response.readEntity(String.class);
            LOG.debugf("Response body: %s", responseBody);

            @SuppressWarnings("unchecked")
            Map<String, Object> result = objectMapper.readValue(responseBody, Map.class);
            
            // Extract translation from response
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) result.get("candidates");
            
            if (candidates == null || candidates.isEmpty()) {
                throw new RuntimeException("Google translation failed: No candidates in response");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            
            if (content == null) {
                throw new RuntimeException("Google translation failed: No content in response");
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            
            if (parts == null || parts.isEmpty()) {
                throw new RuntimeException("Google translation failed: No parts in response");
            }

            String translatedText = (String) parts.get(0).get("text");
            
            if (translatedText == null || translatedText.trim().isEmpty()) {
                throw new RuntimeException("Google translation failed: Empty translation");
            }

            // Clean up the response
            translatedText = translatedText.trim();

            LOG.debugf("Translation result: %s", translatedText);
            return translatedText;

        } catch (Exception e) {
            LOG.error("Google AI translation error", e);
            throw new RuntimeException("Google translation failed: " + e.getMessage(), e);
        } finally {
            client.close();
        }
    }

    /**
     * Validate and normalize text to ensure proper UTF-8 encoding
     */
    private String validateAndNormalizeText(String text) {
        if (text == null) {
            return null;
        }

        try {
            // Convert to bytes and back to ensure proper UTF-8 encoding
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            String normalized = new String(bytes, StandardCharsets.UTF_8);
            
            // Check for replacement characters which indicate encoding issues
            if (normalized.contains("\uFFFD")) {
                LOG.warnf("Text contains invalid UTF-8 characters: %s", text);
                throw new IllegalArgumentException("Text contains invalid UTF-8 characters");
            }
            
            return normalized;
        } catch (Exception e) {
            LOG.errorf("Failed to validate text encoding: %s", e.getMessage());
            throw new IllegalArgumentException("Invalid text encoding: " + e.getMessage(), e);
        }
    }
}

// Made with Bob
