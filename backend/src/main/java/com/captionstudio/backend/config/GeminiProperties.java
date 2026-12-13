package com.captionstudio.backend.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for Google Gemini API integration.
 */
@Validated
@ConfigurationProperties(prefix = "app.gemini")
public record GeminiProperties(
        String apiKey,
        @NotBlank String baseUrl,
        @NotBlank String model,
        @Min(1) int timeoutSeconds,
        @NotBlank String prompt
) {

    private static final Set<String> PLACEHOLDER_VALUES = Set.of(
            "your-gemini-api-key",
            "your-gemini-api-key-here",
            "your_api_key",
            "your-api-key",
            "changeme",
            "placeholder"
    );

    public GeminiProperties {
        apiKey = normalizeApiKey(apiKey);
    }

    public boolean hasConfiguredApiKey() {
        return apiKey != null
                && !apiKey.isBlank()
                && !PLACEHOLDER_VALUES.contains(apiKey.toLowerCase());
    }

    private static String normalizeApiKey(String rawKey) {
        if (rawKey == null) {
            return "";
        }
        String trimmed = rawKey.trim();
        if (trimmed.length() >= 2) {
            boolean doubleQuoted = trimmed.startsWith("\"") && trimmed.endsWith("\"");
            boolean singleQuoted = trimmed.startsWith("'") && trimmed.endsWith("'");
            if (doubleQuoted || singleQuoted) {
                trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
            }
        }
        return trimmed;
    }
}
