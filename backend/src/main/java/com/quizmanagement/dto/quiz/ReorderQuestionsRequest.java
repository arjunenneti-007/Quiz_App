package com.quizmanagement.dto.quiz;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ReorderQuestionsRequest(
        @NotEmpty(message = "Question IDs list is required")
        List<Long> questionIds
) {
}
