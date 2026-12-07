package com.quizmanagement.dto.quiz;

import com.quizmanagement.enums.ResultReleasePolicy;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateQuizRequest(
        @NotBlank(message = "Quiz title is required")
        @Size(max = 200)
        String title,

        String description,
        String instructions,

        @Size(max = 120)
        String subject,

        @Min(value = 1, message = "Duration must be at least 1 minute")
        int durationMinutes,

        @Min(value = 0, message = "Passing marks cannot be negative")
        int passingMarks,

        LocalDateTime startAt,
        LocalDateTime endAt,

        @Min(value = 1, message = "Max attempts must be at least 1")
        int maxAttempts,

        boolean negativeMarking,

        @DecimalMin(value = "0.00", message = "Negative mark per wrong answer cannot be negative")
        BigDecimal negativeMarkPerWrong,

        boolean shuffleQuestions,
        boolean shuffleOptions,
        ResultReleasePolicy resultReleasePolicy,

        @Size(max = 150)
        String audienceDomain,

        Boolean leaderboardEnabled,
        Boolean leaderboardAnonymous,
        Boolean certificateEnabled,
        BigDecimal certificateMinPercentage
) {
    public CreateQuizRequest(
            String title, String description, String instructions, String subject,
            int durationMinutes, int passingMarks, LocalDateTime startAt, LocalDateTime endAt,
            int maxAttempts, boolean negativeMarking, BigDecimal negativeMarkPerWrong,
            boolean shuffleQuestions, boolean shuffleOptions, ResultReleasePolicy resultReleasePolicy,
            String audienceDomain
    ) {
        this(title, description, instructions, subject, durationMinutes, passingMarks, startAt, endAt,
                maxAttempts, negativeMarking, negativeMarkPerWrong, shuffleQuestions, shuffleOptions,
                resultReleasePolicy, audienceDomain, false, false, false, new BigDecimal("60.00"));
    }
}
