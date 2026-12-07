package com.quizmanagement.dto.auth;

import com.quizmanagement.validation.PasswordStrength;
import jakarta.validation.constraints.NotBlank;

public record AcceptInviteRequest(
        @NotBlank(message = "Invitation token is required")
        String token,

        @NotBlank(message = "Password is required")
        @PasswordStrength
        String password,

        @NotBlank(message = "Confirm password is required")
        String confirmPassword
) {
}
