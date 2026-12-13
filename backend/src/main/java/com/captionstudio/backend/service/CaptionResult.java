package com.captionstudio.backend.service;

/**
 * Result returned by the Gemini captioning service.
 */
public record CaptionResult(String caption, String model) {
}
