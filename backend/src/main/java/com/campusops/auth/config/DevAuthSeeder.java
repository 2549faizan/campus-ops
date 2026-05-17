package com.campusops.auth.config;

import com.campusops.auth.entity.AccountStatus;
import com.campusops.auth.entity.AssignmentStatus;
import com.campusops.auth.entity.RoleEntity;
import com.campusops.auth.entity.UserEntity;
import com.campusops.auth.entity.UserRoleAssignmentEntity;
import com.campusops.auth.repository.RoleRepository;
import com.campusops.auth.repository.UserRepository;
import com.campusops.auth.repository.UserRoleAssignmentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DevAuthSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleAssignmentRepository assignmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedEnabled;

    public DevAuthSeeder(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleAssignmentRepository assignmentRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.enabled:true}") boolean seedEnabled
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.assignmentRepository = assignmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled || userRepository.existsByEmailIgnoreCase("admin@campusops.local")) {
            return;
        }

        RoleEntity superAdminRole = roleRepository.findByRoleCodeAndDeletedFalse("SUPER_ADMIN")
                .orElseThrow(() -> new IllegalStateException("SUPER_ADMIN role is missing"));

        UserEntity user = new UserEntity();
        user.setEmail("admin@campusops.local");
        user.setPasswordHash(passwordEncoder.encode("Admin@123"));
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setActiveRoleCode("SUPER_ADMIN");
        userRepository.save(user);

        UserRoleAssignmentEntity assignment = new UserRoleAssignmentEntity();
        assignment.setUser(user);
        assignment.setRole(superAdminRole);
        assignment.setStatus(AssignmentStatus.ACTIVE);
        assignmentRepository.save(assignment);
    }
}
