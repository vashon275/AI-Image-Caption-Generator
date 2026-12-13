package com.captionstudio.backend.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Cross-Origin Resource Sharing (CORS).
 */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(
        List<String> allowedOrigins,
        List<String> allowedOriginPatterns
) {

    public CorsProperties {
        allowedOrigins = allowedOrigins == null ? List.of("http://localhost:3000") : List.copyOf(allowedOrigins);
        allowedOriginPatterns = allowedOriginPatterns == null
                ? List.of("http://localhost:3000", "http://127.0.0.1:3000", "https://*.vercel.app")
                : List.copyOf(allowedOriginPatterns);
    }
}
