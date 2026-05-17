package com.campusops.shared.response;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
        boolean success,
        String code,
        String message,
        List<ValidationErrorResponse> errors,
        String traceId,
        Instant timestamp
) {

    public static ErrorResponse of(String code, String message, String traceId) {
        return new ErrorResponse(false, code, message, List.of(), traceId, Instant.now());
    }

    public static ErrorResponse validation(
            String message,
            List<ValidationErrorResponse> errors,
            String traceId
    ) {
        return new ErrorResponse(false, "VALIDATION_FAILED", message, errors, traceId, Instant.now());
    }
}
