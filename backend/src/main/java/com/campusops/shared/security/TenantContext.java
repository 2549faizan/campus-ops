package com.campusops.shared.security;

import java.util.Optional;
import java.util.UUID;

public final class TenantContext {

    private static final ThreadLocal<UUID> COLLEGE_ID = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setCollegeId(UUID collegeId) {
        COLLEGE_ID.set(collegeId);
    }

    public static Optional<UUID> getCollegeId() {
        return Optional.ofNullable(COLLEGE_ID.get());
    }

    public static void clear() {
        COLLEGE_ID.remove();
    }
}
