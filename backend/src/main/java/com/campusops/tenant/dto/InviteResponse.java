package com.campusops.tenant.dto;

import com.campusops.tenant.entity.InviteStatus;
import com.campusops.tenant.entity.OnboardingInviteEntity;

import java.time.Instant;
import java.util.UUID;

public record InviteResponse(
        UUID id,
        UUID collegeId,
        String inviteeEmail,
        String inviteeRoleCode,
        InviteStatus inviteStatus,
        Instant expiresAt,
        Instant acceptedAt,
        Instant createdAt
) {

    public static InviteResponse from(OnboardingInviteEntity invite) {
        return new InviteResponse(
                invite.getId(),
                invite.getCollege().getId(),
                invite.getInviteeEmail(),
                invite.getInviteeRoleCode(),
                invite.getInviteStatus(),
                invite.getExpiresAt(),
                invite.getAcceptedAt(),
                invite.getCreatedAt()
        );
    }
}
