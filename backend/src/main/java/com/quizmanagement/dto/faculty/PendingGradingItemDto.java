package com.quizmanagement.dto.faculty;

import com.quizmanagement.enums.QuestionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PendingGradingItemDto(
        Long attemptAnswerId,
        Long attemptId,
        Long quizId,
        String quizTitle,
        Long studentId,
        String studentName,
        String studentEmail,
        Long questionId,
        String questionText,
        QuestionType questionType,
        int maxMarks,
        String textAnswer,
        BigDecimal manualMarksAwarded,
        String facultyFeedback,
        LocalDateTime submittedAt
) {
}
