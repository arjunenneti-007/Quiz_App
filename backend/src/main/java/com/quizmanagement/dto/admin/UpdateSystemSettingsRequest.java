package com.quizmanagement.dto.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateSystemSettingsRequest(
        @NotBlank(message = "Platform name is required")
        @Size(max = 100)
        String platformName,

        @NotBlank
        @Pattern(regexp = "^(IMMEDIATE|AFTER_CLOSE|MANUAL)$", message = "Invalid default release policy")
        String defaultResultReleasePolicy,

        @Min(value = 1, message = "Default quiz duration must be at least 1 minute")
        int defaultQuizDurationMinutes,

        @Min(value = 5, message = "Session timeout must be at least 5 minutes")
        int sessionTimeoutMinutes,

        boolean maintenanceMode
) {
}
