package com.quizmanagement.dto.user;

import com.quizmanagement.enums.AccountStatus;
import com.quizmanagement.enums.RoleName;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Set;

public record UserProfileDto(
        Long id,
        String fullName,
        String email,
        AccountStatus accountStatus,
        boolean emailVerified,
        String themePreference,
        String accentColor,
        String department,
        Set<RoleName> roles,
        LocalDateTime lastLoginAt,
        Instant createdAt
) {
}
