package com.campusops.auth.security;

import java.util.List;
import java.util.UUID;

public record AuthPrincipal(
        UUID userId,
        UUID collegeId,
        String email,
        String activeRole,
        List<String> roles
) {
}
