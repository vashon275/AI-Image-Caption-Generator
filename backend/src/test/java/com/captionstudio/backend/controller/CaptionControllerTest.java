package com.captionstudio.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.captionstudio.backend.config.CorsConfig;
import com.captionstudio.backend.config.CorsProperties;
import com.captionstudio.backend.exception.GlobalExceptionHandler;
import com.captionstudio.backend.exception.ImageTooLargeException;
import com.captionstudio.backend.exception.MissingApiKeyException;
import com.captionstudio.backend.exception.UnsupportedImageTypeException;
import com.captionstudio.backend.service.CaptionResult;
import com.captionstudio.backend.service.GeminiCaptionService;
import com.captionstudio.backend.service.ImageValidationService;
import com.captionstudio.backend.service.ValidatedImage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CaptionController.class)
@Import({GlobalExceptionHandler.class, CorsConfig.class})
@EnableConfigurationProperties(CorsProperties.class)
class CaptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ImageValidationService imageValidationService;

    @MockitoBean
    private GeminiCaptionService geminiCaptionService;

    @Test
    void postCaptionsReturnsGeneratedCaptionAndCorsHeader() throws Exception {
        byte[] bytes = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00};
        MockMultipartFile file = new MockMultipartFile("image", "sample.jpg", "image/jpeg", bytes);

        when(imageValidationService.validate(any()))
                .thenReturn(new ValidatedImage(bytes, "image/jpeg", "sample.jpg", bytes.length));
        when(geminiCaptionService.generateCaption(any()))
                .thenReturn(new CaptionResult("Ceramic cup of espresso on a stone table.", "gemini-2.5-flash"));

        mockMvc.perform(multipart("/api/captions")
                        .file(file)
                        .header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(jsonPath("$.caption").value("Ceramic cup of espresso on a stone table."))
                .andExpect(jsonPath("$.model").doesNotExist());
    }

    @Test
    void corsPreflightAllowsLocalhost3000() throws Exception {
        mockMvc.perform(options("/api/captions")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Methods", org.hamcrest.Matchers.containsString("POST")));
    }

    @Test
    void corsPreflightAllowsVercelDeploymentOrigin() throws Exception {
        mockMvc.perform(options("/api/captions")
                        .header("Origin", "https://ai-image-caption-generator-six.vercel.app")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://ai-image-caption-generator-six.vercel.app"))
                .andExpect(header().string("Access-Control-Allow-Methods", org.hamcrest.Matchers.containsString("POST")));
    }

    @Test
    void postCaptionsMissingImagePartReturnsBadRequest() throws Exception {
        MockMultipartFile otherPart = new MockMultipartFile("file", "sample.jpg", "image/jpeg", new byte[]{1, 2});

        mockMvc.perform(multipart("/api/captions").file(otherPart))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Required multipart field 'image' is missing."));
    }

    @Test
    void postCaptionsUnsupportedTypeReturns415() throws Exception {
        MockMultipartFile file = new MockMultipartFile("image", "notes.txt", "text/plain", "hello".getBytes());
        when(imageValidationService.validate(any()))
                .thenThrow(new UnsupportedImageTypeException("Unsupported image media type 'text/plain'."));

        mockMvc.perform(multipart("/api/captions").file(file))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.message").value("Unsupported image media type 'text/plain'."));
    }

    @Test
    void postCaptionsTooLargeReturns413() throws Exception {
        MockMultipartFile file = new MockMultipartFile("image", "huge.jpg", "image/jpeg", new byte[]{1, 2});
        when(imageValidationService.validate(any()))
                .thenThrow(new ImageTooLargeException("Uploaded image exceeds the maximum allowed size of 10 MB."));

        mockMvc.perform(multipart("/api/captions").file(file))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.status").value(413))
                .andExpect(jsonPath("$.message").value("Uploaded image exceeds the maximum allowed size of 10 MB."));
    }

    @Test
    void postCaptionsMissingApiKeyReturns503() throws Exception {
        byte[] bytes = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00};
        MockMultipartFile file = new MockMultipartFile("image", "sample.jpg", "image/jpeg", bytes);

        when(imageValidationService.validate(any()))
                .thenReturn(new ValidatedImage(bytes, "image/jpeg", "sample.jpg", bytes.length));
        when(geminiCaptionService.generateCaption(any()))
                .thenThrow(new MissingApiKeyException("GEMINI_API_KEY is not configured on the server."));

        mockMvc.perform(multipart("/api/captions").file(file))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value("GEMINI_API_KEY is not configured on the server."));
    }

    @Test
    void healthEndpointReturnsUp() throws Exception {
        mockMvc.perform(get("/api/health").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
