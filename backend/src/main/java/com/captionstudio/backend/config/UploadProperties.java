package com.captionstudio.backend.config;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for image upload limits.
 */
@Validated
@ConfigurationProperties(prefix = "app.upload")
public record UploadProperties(@Positive long maxSizeBytes) {
}
