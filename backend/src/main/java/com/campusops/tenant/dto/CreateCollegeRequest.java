package com.campusops.tenant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCollegeRequest(
        @NotBlank @Size(max = 180) String collegeName,
        @NotBlank @Size(max = 60) @Pattern(regexp = "^[A-Z0-9_-]+$") String collegeCode,
        @NotBlank @Email @Size(max = 255) String contactEmail,
        @Pattern(regexp = "^(\\+\\d{1,4}\\s)?\\d{0,12}$", message = "Phone number must contain up to 12 digits")
        @Size(max = 32) String contactPhone
) {
}
