package com.campusops.tenant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateInviteRequest(
        @NotBlank @Email @Size(max = 255) String inviteeEmail,
        @NotBlank @Pattern(regexp = "^(DEAN|SUPER_ADMIN)$") String inviteeRoleCode
) {
}
