package com.quizmanagement.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
        String fullName,

        @Pattern(regexp = "^(light|dark|system)$", message = "Theme preference must be light, dark, or system")
        String themePreference,

        @Pattern(regexp = "^(indigo|emerald|violet|amber|rose)$", message = "Accent color must be indigo, emerald, violet, amber, or rose")
        String accentColor,

        @Size(max = 120, message = "Department must be at most 120 characters")
        String department
) {
}
