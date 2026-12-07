package com.quizmanagement.dto.admin;

public record SystemSettingsDto(
        String platformName,
        String defaultResultReleasePolicy,
        int defaultQuizDurationMinutes,
        int sessionTimeoutMinutes,
        boolean maintenanceMode,
        boolean smtpConfigured
) {
}
