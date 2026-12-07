package com.quizmanagement.config;

import com.quizmanagement.entity.Role;
import com.quizmanagement.entity.User;
import com.quizmanagement.enums.AccountStatus;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.repository.RoleRepository;
import com.quizmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class SuperAdminBootstrap implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin-bootstrap.name:Platform Super Admin}")
    private String adminName;

    @Value("${app.admin-bootstrap.email:}")
    private String adminEmail;

    @Value("${app.admin-bootstrap.password:}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        for (RoleName roleName : RoleName.values()) {
            roleRepository.findByRoleName(roleName)
                    .orElseGet(() -> roleRepository.save(Role.builder().roleName(roleName).build()));
        }

        if (userRepository.countByRoleName(RoleName.SUPER_ADMIN) > 0) {
            return;
        }

        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            log.info("No SUPER_ADMIN exists and ADMIN_BOOTSTRAP_EMAIL/PASSWORD are not set; skipping bootstrap.");
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            log.warn("Cannot bootstrap SUPER_ADMIN: email {} already exists", normalizedEmail);
            return;
        }

        Role superAdminRole = roleRepository.findByRoleName(RoleName.SUPER_ADMIN)
                .orElseThrow(() -> new IllegalStateException("SUPER_ADMIN role missing"));

        User admin = User.builder()
                .fullName(adminName.trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .accountStatus(AccountStatus.ACTIVE)
                .emailVerified(true)
                .roles(Set.of(superAdminRole))
                .build();

        userRepository.save(admin);
        log.info("Initial SUPER_ADMIN account bootstrapped for {}", normalizedEmail);
    }
}
