package com.campusops.auth.service;

import com.campusops.auth.dto.AuthResponse;
import com.campusops.auth.dto.CurrentUserResponse;
import com.campusops.auth.dto.LoginRequest;
import com.campusops.auth.dto.RefreshTokenRequest;
import com.campusops.auth.dto.SwitchRoleRequest;
import com.campusops.auth.entity.AccountStatus;
import com.campusops.auth.entity.AssignmentStatus;
import com.campusops.auth.entity.UserEntity;
import com.campusops.auth.entity.UserSessionEntity;
import com.campusops.auth.repository.UserRepository;
import com.campusops.auth.repository.UserRoleAssignmentRepository;
import com.campusops.auth.repository.UserSessionRepository;
import com.campusops.auth.security.AuthPrincipal;
import com.campusops.auth.security.JwtService;
import com.campusops.auth.security.TokenHashService;
import com.campusops.shared.exception.BusinessException;
import com.campusops.shared.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserRoleAssignmentRepository assignmentRepository;
    private final UserSessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenHashService tokenHashService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long refreshTokenDays;

    public AuthService(
            UserRepository userRepository,
            UserRoleAssignmentRepository assignmentRepository,
            UserSessionRepository sessionRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            TokenHashService tokenHashService,
            @Value("${app.security.refresh-token-days:14}") long refreshTokenDays
    ) {
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenHashService = tokenHashService;
        this.refreshTokenDays = refreshTokenDays;
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress) {
        UserEntity user = userRepository.findByEmailIgnoreCaseAndDeletedFalse(request.email())
                .orElseThrow(() -> invalidCredentials());

        if (user.getAccountStatus() != AccountStatus.ACTIVE ||
                !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }

        List<String> roles = activeRoles(user);
        if (roles.isEmpty()) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "User has no active roles");
        }

        if (user.getActiveRoleCode() == null || !roles.contains(user.getActiveRoleCode())) {
            user.setActiveRoleCode(roles.get(0));
        }

        user.setLastLoginAt(Instant.now());

        return issueTokens(user, roles, request.deviceLabel(), ipAddress);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        UserSessionEntity session = sessionRepository.findByRefreshTokenHashAndDeletedFalse(
                        tokenHashService.sha256(request.refreshToken())
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Invalid refresh token"));

        if (!session.isActive()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Refresh token expired or revoked");
        }

        session.revoke();
        UserEntity user = session.getUser();
        return issueTokens(user, activeRoles(user), session.getDeviceLabel(), session.getIpAddress());
    }

    @Transactional
    public void logout(String refreshToken) {
        sessionRepository.findByRefreshTokenHashAndDeletedFalse(tokenHashService.sha256(refreshToken))
                .ifPresent(UserSessionEntity::revoke);
    }

    @Transactional
    public AuthResponse switchRole(AuthPrincipal principal, SwitchRoleRequest request) {
        UserEntity user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Invalid user"));

        List<String> roles = activeRoles(user);
        if (!roles.contains(request.roleCode())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "Role is not assigned to user");
        }

        user.setActiveRoleCode(request.roleCode());
        return issueTokens(user, roles, "role-switch", null);
    }

    public CurrentUserResponse currentUser(AuthPrincipal principal) {
        return new CurrentUserResponse(
                principal.userId(),
                principal.collegeId(),
                principal.email(),
                principal.activeRole(),
                principal.roles()
        );
    }

    private AuthResponse issueTokens(UserEntity user, List<String> roles, String deviceLabel, String ipAddress) {
        AuthPrincipal principal = new AuthPrincipal(
                user.getId(),
                user.getCollegeId(),
                user.getEmail(),
                user.getActiveRoleCode(),
                roles
        );
        String accessToken = jwtService.createAccessToken(principal);
        String refreshToken = newRefreshToken();

        UserSessionEntity session = new UserSessionEntity();
        session.setUser(user);
        session.setRefreshTokenHash(tokenHashService.sha256(refreshToken));
        session.setDeviceLabel(deviceLabel);
        session.setIpAddress(ipAddress);
        session.setExpiresAt(Instant.now().plus(refreshTokenDays, ChronoUnit.DAYS));
        sessionRepository.save(session);

        return new AuthResponse(
                accessToken,
                refreshToken,
                user.getId(),
                user.getCollegeId(),
                user.getEmail(),
                user.getActiveRoleCode(),
                roles
        );
    }

    private List<String> activeRoles(UserEntity user) {
        return assignmentRepository.findByUserIdAndStatusAndDeletedFalse(user.getId(), AssignmentStatus.ACTIVE)
                .stream()
                .map(assignment -> assignment.getRole().getRoleCode())
                .sorted()
                .toList();
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private BusinessException invalidCredentials() {
        return new BusinessException(ErrorCode.UNAUTHORIZED, "Invalid email or password");
    }
}
