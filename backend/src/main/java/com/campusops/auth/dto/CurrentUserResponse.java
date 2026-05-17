package com.campusops.auth.dto;

import java.util.List;
import java.util.UUID;

public record CurrentUserResponse(
        UUID userId,
        UUID collegeId,
        String email,
        String activeRole,
        List<String> roles
) {
}
