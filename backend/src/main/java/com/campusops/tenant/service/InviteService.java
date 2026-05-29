package com.campusops.tenant.service;

import com.campusops.auth.security.TokenHashService;
import com.campusops.shared.exception.ResourceNotFoundException;
import com.campusops.tenant.dto.CreateInviteRequest;
import com.campusops.tenant.dto.InviteResponse;
import com.campusops.tenant.entity.CollegeEntity;
import com.campusops.tenant.entity.InviteStatus;
import com.campusops.tenant.entity.OnboardingInviteEntity;
import com.campusops.tenant.repository.CollegeRepository;
import com.campusops.tenant.repository.OnboardingInviteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
public class InviteService {

    private final CollegeRepository collegeRepository;
    private final OnboardingInviteRepository inviteRepository;
    private final TokenHashService tokenHashService;
    private final SecureRandom secureRandom = new SecureRandom();

    public InviteService(
            CollegeRepository collegeRepository,
            OnboardingInviteRepository inviteRepository,
            TokenHashService tokenHashService
    ) {
        this.collegeRepository = collegeRepository;
        this.inviteRepository = inviteRepository;
        this.tokenHashService = tokenHashService;
    }

    @Transactional
    public InviteResponse create(UUID collegeId, CreateInviteRequest request) {
        CollegeEntity college = collegeRepository.findById(collegeId)
                .filter(entity -> !entity.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("College not found"));

        OnboardingInviteEntity invite = new OnboardingInviteEntity();
        invite.setCollege(college);
        invite.setInviteeEmail(request.inviteeEmail().trim().toLowerCase());
        invite.setInviteeRoleCode(request.inviteeRoleCode());
        invite.setInviteTokenHash(tokenHashService.sha256(newInviteToken()));
        invite.setInviteStatus(InviteStatus.PENDING);
        invite.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));

        return InviteResponse.from(inviteRepository.save(invite));
    }

    @Transactional(readOnly = true)
    public List<InviteResponse> list(UUID collegeId) {
        return inviteRepository.findByCollegeIdAndDeletedFalse(collegeId)
                .stream()
                .map(InviteResponse::from)
                .toList();
    }

    private String newInviteToken() {
        byte[] bytes = new byte[36];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
