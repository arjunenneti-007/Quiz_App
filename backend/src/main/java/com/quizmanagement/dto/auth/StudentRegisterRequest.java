package com.quizmanagement.dto.auth;

import com.quizmanagement.validation.PasswordStrength;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRegisterRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
        String fullName,

        @NotBlank(message = "College email is required")
        @Email(message = "Invalid email format")
        @Size(max = 190)
        String email,

        @NotBlank(message = "Password is required")
        @PasswordStrength
        String password,

        @NotBlank(message = "Confirm password is required")
        String confirmPassword
) {
}
