package com.quizmanagement.dto.quiz;

import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.enums.ResultReleasePolicy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public record QuizSummaryDto(
        Long id,
        String title,
        String description,
        String subject,
        Long facultyId,
        String facultyName,
        int durationMinutes,
        int totalMarks,
        int passingMarks,
        int questionCount,
        LocalDateTime startAt,
        LocalDateTime endAt,
        int maxAttempts,
        boolean negativeMarking,
        BigDecimal negativeMarkPerWrong,
        boolean resultsReleased,
        String audienceDomain,
        boolean leaderboardEnabled,
        boolean leaderboardAnonymous,
        boolean certificateEnabled,
        BigDecimal certificateMinPercentage,
        QuizStatus status,
        ResultReleasePolicy resultReleasePolicy,
        long attemptCount,
        long myAttemptsUsed,
        String availabilityStatus,
        Instant createdAt
) {
}
