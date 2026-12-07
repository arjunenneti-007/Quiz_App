package com.quizmanagement.dto.attempt;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SavedAnswerDto(
        Long questionId,
        Long selectedOptionId,
        boolean markedForReview,
        String selectedOptionIdsJson,
        String textAnswer,
        String structuredAnswerJson,
        BigDecimal manualMarksAwarded,
        String facultyFeedback,
        LocalDateTime answeredAt
) {
}
