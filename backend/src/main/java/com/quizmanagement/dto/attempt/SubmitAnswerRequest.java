package com.quizmanagement.dto.attempt;

import jakarta.validation.constraints.NotNull;

public record SubmitAnswerRequest(
        @NotNull(message = "Question ID is required")
        Long questionId,

        Long selectedOptionId,
        Boolean markedForReview,
        String selectedOptionIdsJson,
        String textAnswer,
        String structuredAnswerJson
) {
    public SubmitAnswerRequest(Long questionId, Long selectedOptionId, Boolean markedForReview) {
        this(questionId, selectedOptionId, markedForReview, null, null, null);
    }
}
