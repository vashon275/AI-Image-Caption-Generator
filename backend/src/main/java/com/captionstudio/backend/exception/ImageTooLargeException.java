package com.captionstudio.backend.exception;

/**
 * Thrown when an uploaded image exceeds the configured maximum byte size.
 */
public class ImageTooLargeException extends RuntimeException {

    public ImageTooLargeException(String message) {
        super(message);
    }
}
