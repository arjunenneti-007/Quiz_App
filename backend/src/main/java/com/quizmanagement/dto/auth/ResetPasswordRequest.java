package com.quizmanagement.dto.auth;

import com.quizmanagement.validation.PasswordStrength;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(
        @NotBlank(message = "Reset token is required")
        String token,

        @NotBlank(message = "New password is required")
        @PasswordStrength
        String newPassword,

        @NotBlank(message = "Confirm password is required")
        String confirmPassword
) {
}
