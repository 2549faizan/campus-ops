package com.campusops.tenant.repository;

import com.campusops.tenant.entity.OnboardingRequestEntity;
import com.campusops.tenant.entity.OnboardingRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OnboardingRequestRepository extends JpaRepository<OnboardingRequestEntity, UUID> {

    List<OnboardingRequestEntity> findByRequestStatusAndDeletedFalse(OnboardingRequestStatus status);
}
