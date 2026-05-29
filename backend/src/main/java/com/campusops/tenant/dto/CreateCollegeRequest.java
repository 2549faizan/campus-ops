package com.campusops.tenant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCollegeRequest(
        @NotBlank @Size(max = 180) String collegeName,
        @NotBlank @Size(max = 60) @Pattern(regexp = "^[A-Z0-9_-]+$") String collegeCode,
        @NotBlank @Email @Size(max = 255) String contactEmail,
        @Size(max = 32) String contactPhone
) {
}
