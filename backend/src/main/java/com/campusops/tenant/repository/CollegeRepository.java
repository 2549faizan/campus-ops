package com.campusops.tenant.repository;

import com.campusops.tenant.entity.CollegeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CollegeRepository extends JpaRepository<CollegeEntity, UUID> {

    Optional<CollegeEntity> findByCollegeCodeAndDeletedFalse(String collegeCode);

    boolean existsByCollegeCodeIgnoreCase(String collegeCode);
}
