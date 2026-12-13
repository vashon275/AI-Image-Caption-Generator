package com.captionstudio.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Logs whether GEMINI_API_KEY was loaded when the application starts (without exposing the key).
 */
@Component
public class GeminiStartupCheck implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(GeminiStartupCheck.class);

    private final GeminiProperties geminiProperties;

    public GeminiStartupCheck(GeminiProperties geminiProperties) {
        this.geminiProperties = geminiProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (geminiProperties.hasConfiguredApiKey()) {
            log.info("Gemini API key loaded for model '{}'.", geminiProperties.model());
        } else {
            log.warn("GEMINI_API_KEY is not configured. Set GEMINI_API_KEY in backend/.env or as an environment variable and restart the backend.");
        }
    }
}
