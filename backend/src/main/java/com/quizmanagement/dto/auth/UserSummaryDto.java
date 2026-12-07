package com.quizmanagement.dto.auth;

import com.quizmanagement.enums.AccountStatus;
import com.quizmanagement.enums.RoleName;

import java.util.Set;

public record UserSummaryDto(
        Long id,
        String fullName,
        String email,
        AccountStatus accountStatus,
        boolean emailVerified,
        String themePreference,
        String accentColor,
        String department,
        Set<RoleName> roles
) {
}
