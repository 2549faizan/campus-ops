package com.campusops.tenant.repository;

import com.campusops.tenant.entity.OnboardingInviteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface OnboardingInviteRepository extends JpaRepository<OnboardingInviteEntity, UUID> {

    Optional<OnboardingInviteEntity> findByInviteTokenHashAndDeletedFalse(String inviteTokenHash);

    List<OnboardingInviteEntity> findByCollegeIdAndDeletedFalse(UUID collegeId);
}
