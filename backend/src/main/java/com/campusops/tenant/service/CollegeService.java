package com.campusops.tenant.service;

import com.campusops.shared.exception.BusinessException;
import com.campusops.shared.exception.ErrorCode;
import com.campusops.shared.exception.ResourceNotFoundException;
import com.campusops.tenant.dto.CollegeResponse;
import com.campusops.tenant.dto.CreateCollegeRequest;
import com.campusops.tenant.entity.CollegeEntity;
import com.campusops.tenant.entity.CollegeStatus;
import com.campusops.tenant.repository.CollegeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CollegeService {

    private final CollegeRepository collegeRepository;

    public CollegeService(CollegeRepository collegeRepository) {
        this.collegeRepository = collegeRepository;
    }

    @Transactional
    public CollegeResponse create(CreateCollegeRequest request) {
        String normalizedCode = request.collegeCode().trim().toUpperCase();
        if (collegeRepository.existsByCollegeCodeIgnoreCase(normalizedCode)) {
            throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "College code already exists");
        }

        CollegeEntity college = new CollegeEntity();
        college.setCollegeName(request.collegeName().trim());
        college.setCollegeCode(normalizedCode);
        college.setContactEmail(request.contactEmail());
        college.setContactPhone(request.contactPhone());
        college.setStatus(CollegeStatus.DRAFT);

        return CollegeResponse.from(collegeRepository.save(college));
    }

    @Transactional(readOnly = true)
    public List<CollegeResponse> list() {
        return collegeRepository.findAll()
                .stream()
                .filter(college -> !college.isDeleted())
                .map(CollegeResponse::from)
                .toList();
    }

    @Transactional
    public CollegeResponse activate(UUID id) {
        CollegeEntity college = findCollege(id);
        college.setStatus(CollegeStatus.ACTIVE);
        college.setActivatedAt(Instant.now());
        college.setSuspendedAt(null);
        return CollegeResponse.from(college);
    }

    @Transactional
    public CollegeResponse suspend(UUID id) {
        CollegeEntity college = findCollege(id);
        if (college.getStatus() == CollegeStatus.ARCHIVED) {
            throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "Archived college cannot be suspended");
        }

        college.setStatus(CollegeStatus.SUSPENDED);
        college.setSuspendedAt(Instant.now());
        return CollegeResponse.from(college);
    }

    private CollegeEntity findCollege(UUID id) {
        return collegeRepository.findById(id)
                .filter(college -> !college.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("College not found"));
    }
}
