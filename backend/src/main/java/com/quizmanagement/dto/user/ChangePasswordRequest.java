package com.quizmanagement.dto.user;

import com.quizmanagement.validation.PasswordStrength;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(
        @NotBlank(message = "Current password is required")
        String currentPassword,

        @NotBlank(message = "New password is required")
        @PasswordStrength
        String newPassword,

        @NotBlank(message = "Confirm password is required")
        String confirmPassword
) {
}
