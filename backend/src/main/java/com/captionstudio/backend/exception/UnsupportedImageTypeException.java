package com.captionstudio.backend.exception;

/**
 * Thrown when the uploaded file is not a supported image format (PNG, JPEG, WEBP, or GIF).
 */
public class UnsupportedImageTypeException extends RuntimeException {

    public UnsupportedImageTypeException(String message) {
        super(message);
    }
}
