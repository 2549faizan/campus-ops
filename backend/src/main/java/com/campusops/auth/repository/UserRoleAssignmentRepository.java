package com.campusops.auth.repository;

import com.campusops.auth.entity.AssignmentStatus;
import com.campusops.auth.entity.UserRoleAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserRoleAssignmentRepository extends JpaRepository<UserRoleAssignmentEntity, UUID> {

    List<UserRoleAssignmentEntity> findByUserIdAndStatusAndDeletedFalse(UUID userId, AssignmentStatus status);
}
