package com.campusops.auth.dto;

import java.util.List;
import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        UUID userId,
        UUID collegeId,
        String email,
        String activeRole,
        List<String> roles
) {
}
