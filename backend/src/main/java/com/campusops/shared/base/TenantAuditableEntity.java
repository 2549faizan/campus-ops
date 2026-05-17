package com.campusops.shared.base;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

import java.util.UUID;

@MappedSuperclass
public abstract class TenantAuditableEntity extends AuditableEntity {

    @Column(name = "college_id", nullable = false, updatable = false)
    private UUID collegeId;

    public UUID getCollegeId() {
        return collegeId;
    }

    public void setCollegeId(UUID collegeId) {
        this.collegeId = collegeId;
    }
}
