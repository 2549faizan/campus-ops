package com.campusops.tenant.dto;

import com.campusops.tenant.entity.CollegeEntity;
import com.campusops.tenant.entity.CollegeStatus;

import java.time.Instant;
import java.util.UUID;

public record CollegeResponse(
        UUID id,
        String collegeName,
        String collegeCode,
        String contactEmail,
        String contactPhone,
        CollegeStatus status,
        Instant activatedAt,
        Instant suspendedAt,
        Instant createdAt
) {

    public static CollegeResponse from(CollegeEntity college) {
        return new CollegeResponse(
                college.getId(),
                college.getCollegeName(),
                college.getCollegeCode(),
                college.getContactEmail(),
                college.getContactPhone(),
                college.getStatus(),
                college.getActivatedAt(),
                college.getSuspendedAt(),
                college.getCreatedAt()
        );
    }
}
