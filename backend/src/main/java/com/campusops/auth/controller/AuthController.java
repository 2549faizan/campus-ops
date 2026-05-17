package com.campusops.auth.controller;

import com.campusops.auth.dto.AuthResponse;
import com.campusops.auth.dto.CurrentUserResponse;
import com.campusops.auth.dto.LoginRequest;
import com.campusops.auth.dto.LogoutRequest;
import com.campusops.auth.dto.RefreshTokenRequest;
import com.campusops.auth.dto.SwitchRoleRequest;
import com.campusops.auth.security.AuthPrincipal;
import com.campusops.auth.service.AuthService;
import com.campusops.shared.constants.ApiPaths;
import com.campusops.shared.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.success("Login successful", authService.login(request, servletRequest.getRemoteAddr()));
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success("Token refreshed", authService.refresh(request));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request.refreshToken());
        return ApiResponse.success("Logout successful");
    }

    @PostMapping("/switch-role")
    public ApiResponse<AuthResponse> switchRole(
            Authentication authentication,
            @Valid @RequestBody SwitchRoleRequest request
    ) {
        return ApiResponse.success(
                "Role switched",
                authService.switchRole((AuthPrincipal) authentication.getPrincipal(), request)
        );
    }

    @GetMapping("/me")
    public ApiResponse<CurrentUserResponse> me(Authentication authentication) {
        return ApiResponse.success(authService.currentUser((AuthPrincipal) authentication.getPrincipal()));
    }
}
