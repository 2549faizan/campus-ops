package com.campusops.shared.security;

import java.util.Optional;
import java.util.UUID;

public record CurrentUserContext(
        UUID userId,
        UUID collegeId,
        String activeRole
) {

    public static Optional<CurrentUserContext> current() {
        return Optional.empty();
    }
}
