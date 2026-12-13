package com.captionstudio.backend.controller;

import com.captionstudio.backend.dto.CaptionResponse;
import com.captionstudio.backend.service.CaptionResult;
import com.captionstudio.backend.service.GeminiCaptionService;
import com.captionstudio.backend.service.ImageValidationService;
import com.captionstudio.backend.service.ValidatedImage;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * REST controller exposing image caption generation endpoints.
 */
@RestController
@RequestMapping("/api")
public class CaptionController {

    private final ImageValidationService imageValidationService;
    private final GeminiCaptionService geminiCaptionService;

    public CaptionController(
            ImageValidationService imageValidationService,
            GeminiCaptionService geminiCaptionService
    ) {
        this.imageValidationService = imageValidationService;
        this.geminiCaptionService = geminiCaptionService;
    }

    @PostMapping(
            path = "/captions",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CaptionResponse> generateCaption(@RequestParam("image") MultipartFile image) {
        ValidatedImage validatedImage = imageValidationService.validate(image);
        CaptionResult result = geminiCaptionService.generateCaption(validatedImage);

        return ResponseEntity.ok(new CaptionResponse(result.caption()));
    }

    @GetMapping(path = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
