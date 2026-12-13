package com.captionstudio.backend.service;

/**
 * Verified image payload ready to be sent to Gemini.
 */
public record ValidatedImage(
        byte[] bytes,
        String mimeType,
        String originalFilename,
        long sizeBytes
) {
}
