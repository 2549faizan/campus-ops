package com.campusops.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record SwitchRoleRequest(
        @NotBlank String roleCode
) {
}
