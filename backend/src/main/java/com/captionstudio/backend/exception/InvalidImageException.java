package com.captionstudio.backend.exception;

/**
 * Thrown when the uploaded image is missing, empty, or unreadable.
 */
public class InvalidImageException extends RuntimeException {

    public InvalidImageException(String message) {
        super(message);
    }

    public InvalidImageException(String message, Throwable cause) {
        super(message, cause);
    }
}
