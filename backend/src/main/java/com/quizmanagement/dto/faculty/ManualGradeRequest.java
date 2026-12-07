package com.quizmanagement.dto.faculty;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ManualGradeRequest(
        @NotNull(message = "Marks are required")
        @DecimalMin(value = "0.00", message = "Marks cannot be negative")
        BigDecimal marks,

        String feedback
) {
}
