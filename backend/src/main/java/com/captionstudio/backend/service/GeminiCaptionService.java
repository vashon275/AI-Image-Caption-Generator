package com.captionstudio.backend.service;

import com.captionstudio.backend.config.GeminiProperties;
import com.captionstudio.backend.exception.GeminiApiException;
import com.captionstudio.backend.exception.MissingApiKeyException;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * Integrates with the Google Gemini REST API to generate captions for validated images.
 */
@Service
public class GeminiCaptionService {

    private static final Logger log = LoggerFactory.getLogger(GeminiCaptionService.class);

    private final RestClient geminiRestClient;
    private final GeminiProperties geminiProperties;
    private final ObjectMapper objectMapper;

    public GeminiCaptionService(
            RestClient geminiRestClient,
            GeminiProperties geminiProperties,
            ObjectMapper objectMapper
    ) {
        this.geminiRestClient = geminiRestClient;
        this.geminiProperties = geminiProperties;
        this.objectMapper = objectMapper;
    }

    public CaptionResult generateCaption(ValidatedImage image) {
        if (!geminiProperties.hasConfiguredApiKey()) {
            throw new MissingApiKeyException(
                    "GEMINI_API_KEY is not configured on the server. Set GEMINI_API_KEY in backend/.env or as an environment variable and restart the backend."
            );
        }
        String apiKey = geminiProperties.apiKey();

        String base64Image = Base64.getEncoder().encodeToString(image.bytes());
        GeminiRequest requestPayload = new GeminiRequest(
                List.of(new Content(List.of(
                        Part.inlineData(image.mimeType(), base64Image),
                        Part.text(geminiProperties.prompt())
                ))),
                new GenerationConfig(0.4, 256)
        );

        JsonNode responseJson;
        try {
            responseJson = geminiRestClient.post()
                    .uri("/v1beta/models/{model}:generateContent", geminiProperties.model())
                    .header("x-goog-api-key", apiKey.trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(requestPayload)
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientResponseException ex) {
            throw translateHttpError(ex);
        } catch (ResourceAccessException ex) {
            throw translateConnectivityError(ex);
        }

        String caption = extractCaption(responseJson);
        return new CaptionResult(caption, geminiProperties.model());
    }

    private String extractCaption(JsonNode responseJson) {
        if (responseJson == null) {
            throw new GeminiApiException(HttpStatus.BAD_GATEWAY, "Google Gemini API returned an empty response.");
        }

        JsonNode blockReason = responseJson.path("promptFeedback").path("blockReason");
        if (!blockReason.isMissingNode() && !blockReason.asText("").isBlank()) {
            throw new GeminiApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "The image could not be captioned because the prompt was blocked (" + blockReason.asText() + ")."
            );
        }

        JsonNode candidates = responseJson.path("candidates");
        if (!candidates.isArray() || candidates.isEmpty()) {
            throw new GeminiApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Google Gemini API did not return any caption candidates."
            );
        }

        JsonNode firstCandidate = candidates.get(0);
        JsonNode parts = firstCandidate.path("content").path("parts");
        String caption = "";
        if (parts.isArray()) {
            caption = StreamSupport.stream(parts.spliterator(), false)
                    .map(part -> part.path("text").asText(""))
                    .map(String::trim)
                    .filter(text -> !text.isEmpty())
                    .collect(Collectors.joining(" "));
        }

        if (caption.isBlank()) {
            String finishReason = firstCandidate.path("finishReason").asText("");
            if (!finishReason.isBlank() && !"STOP".equalsIgnoreCase(finishReason)) {
                throw new GeminiApiException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "Google Gemini API stopped before producing a caption (reason: " + finishReason + ")."
                );
            }
            throw new GeminiApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Google Gemini API returned an empty caption."
            );
        }

        return caption;
    }

    private GeminiApiException translateHttpError(RestClientResponseException ex) {
        HttpStatusCode statusCode = ex.getStatusCode();
        String upstreamMessage = extractUpstreamErrorMessage(ex.getResponseBodyAsString());
        log.warn("Gemini API request failed with HTTP status {}: {}", statusCode.value(), upstreamMessage);

        if (statusCode.value() == HttpStatus.TOO_MANY_REQUESTS.value()) {
            return new GeminiApiException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Google Gemini API rate limit or quota exceeded. Please try again shortly.",
                    ex
            );
        }

        if (statusCode.value() == HttpStatus.UNAUTHORIZED.value()
                || statusCode.value() == HttpStatus.FORBIDDEN.value()) {
            return new GeminiApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Google Gemini API rejected the server credentials. Verify GEMINI_API_KEY and model access.",
                    ex
            );
        }

        String message = upstreamMessage != null
                ? "Google Gemini API error: " + upstreamMessage
                : "Google Gemini API returned HTTP " + statusCode.value() + ".";

        return new GeminiApiException(HttpStatus.BAD_GATEWAY, message, ex);
    }

    private GeminiApiException translateConnectivityError(ResourceAccessException ex) {
        Throwable cause = ex.getMostSpecificCause();
        log.warn("Gemini API connectivity error: {}", cause.getMessage());

        if (cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException) {
            return new GeminiApiException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "Timed out waiting for a response from Google Gemini API. Please try again.",
                    ex
            );
        }

        return new GeminiApiException(
                HttpStatus.BAD_GATEWAY,
                "Unable to reach Google Gemini API. Check server network connectivity.",
                ex
        );
    }

    private String extractUpstreamErrorMessage(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String message = root.path("error").path("message").asText("");
            return message.isBlank() ? null : message;
        } catch (Exception ignored) {
            return null;
        }
    }

    private record GeminiRequest(List<Content> contents, GenerationConfig generationConfig) {
    }

    private record Content(List<Part> parts) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record Part(InlineData inline_data, String text) {
        private static Part inlineData(String mimeType, String data) {
            return new Part(new InlineData(mimeType, data), null);
        }

        private static Part text(String text) {
            return new Part(null, text);
        }
    }

    private record InlineData(String mime_type, String data) {
    }

    private record GenerationConfig(double temperature, int maxOutputTokens) {
    }
}
