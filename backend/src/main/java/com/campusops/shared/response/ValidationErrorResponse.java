package com.campusops.shared.response;

public record ValidationErrorResponse(
        String field,
        String message
) {
}
