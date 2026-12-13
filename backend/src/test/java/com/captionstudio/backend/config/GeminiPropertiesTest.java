package com.captionstudio.backend.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.captionstudio.backend.CaptionBackendApplication;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

class GeminiPropertiesTest {

    @Test
    void trimsAndUnquotesApiKeyAndRejectsPlaceholders() {
        GeminiProperties quoted = new GeminiProperties(
                "  \"sample-gemini-key-123\"  ",
                "https://generativelanguage.googleapis.com",
                "gemini-2.5-flash",
                45,
                "Describe this image."
        );
        assertThat(quoted.apiKey()).isEqualTo("sample-gemini-key-123");
        assertThat(quoted.hasConfiguredApiKey()).isTrue();

        GeminiProperties singleQuoted = new GeminiProperties(
                "'sample-gemini-key-456'",
                "https://generativelanguage.googleapis.com",
                "gemini-2.5-flash",
                45,
                "Describe this image."
        );
        assertThat(singleQuoted.apiKey()).isEqualTo("sample-gemini-key-456");
        assertThat(singleQuoted.hasConfiguredApiKey()).isTrue();

        GeminiProperties placeholder = new GeminiProperties(
                "your-gemini-api-key-here",
                "https://generativelanguage.googleapis.com",
                "gemini-2.5-flash",
                45,
                "Describe this image."
        );
        assertThat(placeholder.hasConfiguredApiKey()).isFalse();
    }

    @Test
    void loadsGeminiApiKeyFromLocalEnvFileOnStartup(@TempDir Path tempDir) throws Exception {
        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, "GEMINI_API_KEY=\"local-env-file-key\"\n");

        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(CaptionBackendApplication.class)
                .web(WebApplicationType.NONE)
                .properties("spring.config.import=optional:file:" + envFile.toAbsolutePath() + "[.properties]")
                .run()) {
            GeminiProperties properties = context.getBean(GeminiProperties.class);
            assertThat(properties.apiKey()).isEqualTo("local-env-file-key");
            assertThat(properties.hasConfiguredApiKey()).isTrue();
        }
    }
}
