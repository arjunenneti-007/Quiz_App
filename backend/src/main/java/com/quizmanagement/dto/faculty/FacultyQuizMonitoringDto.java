package com.quizmanagement.dto.faculty;

import com.quizmanagement.enums.QuizStatus;

import java.time.LocalDateTime;

public record FacultyQuizMonitoringDto(
        Long quizId,
        String quizTitle,
        String subject,
        QuizStatus status,
        LocalDateTime startAt,
        LocalDateTime endAt,
        long totalStarted,
        long inProgressCount,
        long submittedCount,
        long autoSubmittedCount
) {
}
