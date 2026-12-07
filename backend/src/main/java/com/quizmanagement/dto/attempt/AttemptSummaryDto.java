package com.quizmanagement.dto.attempt;

import com.quizmanagement.enums.AttemptStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AttemptSummaryDto(
        Long id,
        Long quizId,
        String quizTitle,
        String subject,
        Long studentId,
        String studentName,
        String studentEmail,
        int attemptNumber,
        LocalDateTime startedAt,
        LocalDateTime submittedAt,
        AttemptStatus status,
        int timeTakenSeconds,
        boolean resultReleased,
        BigDecimal obtainedMarks,
        Integer totalMarks,
        BigDecimal percentage,
        Boolean passed
) {
}
