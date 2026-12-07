package com.quizmanagement.dto.admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FacultyInviteRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 120)
        String fullName,

        @NotBlank(message = "Faculty email is required")
        @Email(message = "Invalid email format")
        @Size(max = 190)
        String email
) {
}
