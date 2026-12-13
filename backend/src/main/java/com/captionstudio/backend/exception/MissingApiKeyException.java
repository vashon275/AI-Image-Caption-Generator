package com.captionstudio.backend.exception;

/**
 * Thrown when the GEMINI_API_KEY environment variable is missing or blank.
 */
public class MissingApiKeyException extends RuntimeException {

    public MissingApiKeyException(String message) {
        super(message);
    }
}
