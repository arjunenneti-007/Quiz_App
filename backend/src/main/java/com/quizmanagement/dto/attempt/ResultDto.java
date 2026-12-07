package com.quizmanagement.dto.attempt;

import com.quizmanagement.enums.EvaluationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ResultDto(
        Long id,
        Long attemptId,
        Long quizId,
        String quizTitle,
        Long studentId,
        String studentName,
        String studentEmail,
        BigDecimal obtainedMarks,
        BigDecimal autoMarks,
        BigDecimal manualMarks,
        int totalMarks,
        BigDecimal percentage,
        boolean passed,
        int correctCount,
        int incorrectCount,
        int unansweredCount,
        int timeTakenSeconds,
        boolean released,
        boolean pendingManualGrading,
        EvaluationStatus evaluationStatus,
        LocalDateTime calculatedAt
) {
}
