package com.captionstudio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.captionstudio.backend.config.GeminiProperties;
import com.captionstudio.backend.exception.GeminiApiException;
import com.captionstudio.backend.exception.MissingApiKeyException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class GeminiCaptionServiceTest {

    private MockRestServiceServer mockServer;
    private RestClient restClient;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com");
        mockServer = MockRestServiceServer.bindTo(builder).build();
        restClient = builder.build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void generatesCaptionFromGeminiResponse() {
        GeminiProperties properties = new GeminiProperties(
                "test-secret-key",
                "https://generativelanguage.googleapis.com",
                "gemini-3.5-flash-lite",
                30,
                "Describe this image."
        );
        GeminiCaptionService service = new GeminiCaptionService(restClient, properties, objectMapper);

        byte[] imageBytes = new byte[]{1, 2, 3, 4};
        String expectedBase64 = Base64.getEncoder().encodeToString(imageBytes);

        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", "test-secret-key"))
                .andExpect(jsonPath("$.contents[0].parts[0].inline_data.mime_type").value("image/jpeg"))
                .andExpect(jsonPath("$.contents[0].parts[0].inline_data.data").value(expectedBase64))
                .andExpect(jsonPath("$.contents[0].parts[1].text").value("Describe this image."))
                .andRespond(withSuccess("""
                        {
                          "candidates": [
                            {
                              "content": {
                                "parts": [
                                  { "text": "A coastal lighthouse standing above ocean waves at sunset." }
                                ]
                              },
                              "finishReason": "STOP"
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        CaptionResult result = service.generateCaption(new ValidatedImage(imageBytes, "image/jpeg", "test.jpg", 4));

        assertThat(result.caption()).isEqualTo("A coastal lighthouse standing above ocean waves at sunset.");
        assertThat(result.model()).isEqualTo("gemini-3.5-flash-lite");
        mockServer.verify();
    }

    @Test
    void failsFastWhenApiKeyMissing() {
        GeminiProperties properties = new GeminiProperties(
                "   ",
                "https://generativelanguage.googleapis.com",
                "gemini-2.5-flash",
                30,
                "Describe this image."
        );
        GeminiCaptionService service = new GeminiCaptionService(restClient, properties, objectMapper);

        assertThatThrownBy(() -> service.generateCaption(new ValidatedImage(new byte[]{1}, "image/jpeg", "a.jpg", 1)))
                .isInstanceOf(MissingApiKeyException.class)
                .hasMessageContaining("GEMINI_API_KEY");
    }

    @Test
    void mapsRateLimitErrorToTooManyRequests() {
        GeminiProperties properties = new GeminiProperties(
                "test-secret-key",
                "https://generativelanguage.googleapis.com",
                "gemini-2.5-flash",
                30,
                "Describe this image."
        );
        GeminiCaptionService service = new GeminiCaptionService(restClient, properties, objectMapper);

        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":{\"message\":\"Quota exceeded\"}}"));

        assertThatThrownBy(() -> service.generateCaption(new ValidatedImage(new byte[]{1}, "image/jpeg", "a.jpg", 1)))
                .isInstanceOf(GeminiApiException.class)
                .satisfies(ex -> assertThat(((GeminiApiException) ex).getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS));
    }

    @Test
    void handlesBlockedPromptResponse() {
        GeminiProperties properties = new GeminiProperties(
                "test-secret-key",
                "https://generativelanguage.googleapis.com",
                "gemini-2.5-flash",
                30,
                "Describe this image."
        );
        GeminiCaptionService service = new GeminiCaptionService(restClient, properties, objectMapper);

        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"))
                .andRespond(withSuccess("""
                        {
                          "promptFeedback": {
                            "blockReason": "SAFETY"
                          }
                        }
                        """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> service.generateCaption(new ValidatedImage(new byte[]{1}, "image/jpeg", "a.jpg", 1)))
                .isInstanceOf(GeminiApiException.class)
                .satisfies(ex -> assertThat(((GeminiApiException) ex).getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY));
    }
}
