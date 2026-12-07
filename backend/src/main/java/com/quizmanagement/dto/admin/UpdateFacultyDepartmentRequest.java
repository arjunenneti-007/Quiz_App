package com.quizmanagement.dto.admin;

import jakarta.validation.constraints.Size;

public record UpdateFacultyDepartmentRequest(
        @Size(max = 120, message = "Department must be at most 120 characters")
        String department
) {
}
