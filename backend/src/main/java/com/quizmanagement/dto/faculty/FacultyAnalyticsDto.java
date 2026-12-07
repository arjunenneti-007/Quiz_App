package com.quizmanagement.dto.faculty;

import java.math.BigDecimal;
import java.util.List;

public record FacultyAnalyticsDto(
        long totalQuizzes,
        long totalCompletedAttempts,
        BigDecimal overallAveragePercentage,
        BigDecimal passPercentage,
        BigDecimal failPercentage,
        List<QuizAnalyticsItem> quizBreakdown,
        List<QuestionMissStat> frequentlyMissedQuestions
) {
    public record QuizAnalyticsItem(
            Long quizId,
            String quizTitle,
            long attemptCount,
            long completedCount,
            BigDecimal averagePercentage,
            BigDecimal highestPercentage,
            BigDecimal lowestPercentage,
            BigDecimal passPercentage
    ) {
    }

    public record QuestionMissStat(
            Long questionId,
            Long quizId,
            String quizTitle,
            String questionText,
            long totalAnswered,
            long incorrectCount,
            BigDecimal missRatePercentage
    ) {
    }
}
