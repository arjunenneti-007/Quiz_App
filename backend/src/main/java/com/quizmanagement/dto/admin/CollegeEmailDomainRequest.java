package com.quizmanagement.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CollegeEmailDomainRequest(
        @NotBlank(message = "Domain is required")
        @Pattern(
                regexp = "^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
                message = "Invalid domain format (e.g., anits.edu.in)"
        )
        @Size(max = 150)
        String domain,

        @Size(max = 200)
        String collegeName,

        Boolean active
) {
}
