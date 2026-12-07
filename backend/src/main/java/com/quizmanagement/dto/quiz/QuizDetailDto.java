package com.quizmanagement.dto.quiz;

import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.enums.ResultReleasePolicy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

public record QuizDetailDto(
        Long id,
        String title,
        String description,
        String instructions,
        String subject,
        Long facultyId,
        String facultyName,
        int durationMinutes,
        int totalMarks,
        int passingMarks,
        LocalDateTime startAt,
        LocalDateTime endAt,
        int maxAttempts,
        boolean negativeMarking,
        BigDecimal negativeMarkPerWrong,
        boolean shuffleQuestions,
        boolean shuffleOptions,
        boolean resultsReleased,
        String audienceDomain,
        boolean leaderboardEnabled,
        boolean leaderboardAnonymous,
        boolean certificateEnabled,
        BigDecimal certificateMinPercentage,
        ResultReleasePolicy resultReleasePolicy,
        QuizStatus status,
        long myAttemptsUsed,
        String availabilityStatus,
        boolean eligibleToAttempt,
        List<QuestionDto> questions,
        Instant createdAt
) {
}
