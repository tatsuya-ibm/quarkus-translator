package org.acme;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.nio.charset.StandardCharsets;

@Path("/")
public class TranslationResource {

    private static final Logger LOG = Logger.getLogger(TranslationResource.class);

    @Inject
    DeepLTranslationService deeplService;

    @Inject
    GoogleTranslationService googleService;

    @POST
    @Path("/transd")
    @Consumes({MediaType.APPLICATION_FORM_URLENCODED, MediaType.TEXT_PLAIN})
    @Produces(MediaType.TEXT_PLAIN + "; charset=UTF-8")
    public Response translateWithDeepL(
            @FormParam("text") String formText,
            String plainText,
            @Context HttpHeaders headers) {
        try {
            // Log content type for debugging
            String contentType = headers.getHeaderString(HttpHeaders.CONTENT_TYPE);
            LOG.debugf("Request Content-Type: %s", contentType);
            
            // Support both form data and plain text
            String text = (formText != null && !formText.isEmpty()) ? formText : plainText;
            
            if (text == null || text.trim().isEmpty()) {
                LOG.warn("Empty text parameter received for DeepL translation");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Text parameter is required")
                        .type(MediaType.TEXT_PLAIN + "; charset=UTF-8")
                        .build();
            }

            // Validate UTF-8 encoding
            String validatedText = validateTextEncoding(text);
            LOG.infof("DeepL translation request: %s", validatedText);
            
            String translation = deeplService.translate(validatedText);
            LOG.infof("DeepL translation response: %s", translation);
            
            return Response.ok(translation)
                    .type(MediaType.TEXT_PLAIN + "; charset=UTF-8")
                    .build();

        } catch (IllegalArgumentException e) {
            LOG.warn("Bad request for DeepL translation", e);
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .type(MediaType.TEXT_PLAIN + "; charset=UTF-8")
                    .build();
        } catch (Exception e) {
            LOG.error("DeepL translation failed", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Translation failed: " + e.getMessage())
                    .type(MediaType.TEXT_PLAIN + "; charset=UTF-8")
                    .build();
        }
    }

    @POST
    @Path("/transg")
    @Consumes({MediaType.APPLICATION_FORM_URLENCODED, MediaType.TEXT_PLAIN})
    @Produces(MediaType.TEXT_PLAIN + "; charset=UTF-8")
    public Response translateWithGoogle(
            @FormParam("text") String formText,
            String plainText,
            @Context HttpHeaders headers) {
        try {
            // Log content type for debugging
            String contentType = headers.getHeaderString(HttpHeaders.CONTENT_TYPE);
            LOG.debugf("Request Content-Type: %s", contentType);
            
            // Support both form data and plain text
            String text = (formText != null && !formText.isEmpty()) ? formText : plainText;
            
            if (text == null || text.trim().isEmpty()) {
                LOG.warn("Empty text parameter received for Google translation");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Text parameter is required")
                        .type(MediaType.TEXT_PLAIN + "; charset=UTF-8")
                        .build();
            }

            // Validate UTF-8 encoding
            String validatedText = validateTextEncoding(text);
            LOG.infof("Google translation request: %s", validatedText);
            
            String translation = googleService.translate(validatedText);
            LOG.infof("Google translation response: %s", translation);
            
            return Response.ok(translation)
                    .type(MediaType.TEXT_PLAIN + "; charset=UTF-8")
                    .build();

        } catch (IllegalArgumentException e) {
            LOG.warn("Bad request for Google translation", e);
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .type(MediaType.TEXT_PLAIN + "; charset=UTF-8")
                    .build();
        } catch (Exception e) {
            LOG.error("Google translation failed", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Translation failed: " + e.getMessage())
                    .type(MediaType.TEXT_PLAIN + "; charset=UTF-8")
                    .build();
        }
    }

    /**
     * Validate text encoding to ensure proper UTF-8
     */
    private String validateTextEncoding(String text) {
        if (text == null) {
            return null;
        }
        
        // Convert to bytes and back to ensure proper UTF-8 encoding
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        String validated = new String(bytes, StandardCharsets.UTF_8);
        
        // Check for replacement characters which indicate encoding issues
        if (validated.contains("\uFFFD")) {
            LOG.warnf("Text contains invalid UTF-8 characters, original: %s", text);
            throw new IllegalArgumentException("Text contains invalid UTF-8 characters. Please ensure your request uses UTF-8 encoding.");
        }
        
        return validated;
    }
}

// Made with Bob
