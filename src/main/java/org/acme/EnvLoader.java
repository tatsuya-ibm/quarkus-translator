package org.acme;

import io.github.cdimascio.dotenv.Dotenv;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.jboss.logging.Logger;

import java.io.File;

@ApplicationScoped
public class EnvLoader {

    private static final Logger LOG = Logger.getLogger(EnvLoader.class);

    /**
     * Load .env file on application startup
     * This method is automatically called when the Quarkus application starts
     */
    void onStart(@Observes StartupEvent ev) {
        try {
            // Check if .env file exists
            File envFile = new File(".env");
            if (!envFile.exists()) {
                LOG.warn(".env file not found. Using system environment variables or application.properties defaults.");
                LOG.info("To use .env file, copy .env.template to .env and fill in your API keys.");
                return;
            }

            // Load .env file
            Dotenv dotenv = Dotenv.configure()
                    .directory(".")
                    .filename(".env")
                    .ignoreIfMissing()
                    .load();

            // Set environment variables from .env file
            dotenv.entries().forEach(entry -> {
                String key = entry.getKey();
                String value = entry.getValue();
                
                // Only set if not already set in system environment
                if (System.getenv(key) == null) {
                    System.setProperty(key, value);
                    LOG.debugf("Loaded environment variable from .env: %s", key);
                }
            });

            LOG.info(".env file loaded successfully");

            // Log which API keys are configured (without showing actual values)
            if (System.getProperty("DEEPL_API_KEY") != null || System.getenv("DEEPL_API_KEY") != null) {
                LOG.info("DeepL API key is configured");
            } else {
                LOG.warn("DeepL API key is NOT configured");
            }

            if (System.getProperty("GOOGLE_API_KEY") != null || System.getenv("GOOGLE_API_KEY") != null) {
                LOG.info("Google API key is configured");
            } else {
                LOG.warn("Google API key is NOT configured");
            }

        } catch (Exception e) {
            LOG.error("Failed to load .env file", e);
            LOG.warn("Application will continue with system environment variables or application.properties defaults");
        }
    }
}

// Made with Bob
