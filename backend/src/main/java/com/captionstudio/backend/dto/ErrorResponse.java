package com.captionstudio.backend.dto;

import java.time.Instant;

/**
 * Structured error response returned on validation or upstream API failures.
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
