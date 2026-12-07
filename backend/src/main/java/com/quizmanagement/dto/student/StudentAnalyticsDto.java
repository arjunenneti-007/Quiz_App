package com.quizmanagement.dto.student;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record StudentAnalyticsDto(
        long completedQuizzesCount,
        BigDecimal averagePercentage,
        BigDecimal highestPercentage,
        BigDecimal lowestPercentage,
        List<ScoreTrendPoint> scoreTrend,
        List<QuizPerformanceItem> quizPerformance
) {
    public record ScoreTrendPoint(
            String quizTitle,
            BigDecimal percentage,
            LocalDateTime date
    ) {
    }

    public record QuizPerformanceItem(
            Long quizId,
            String quizTitle,
            BigDecimal obtainedMarks,
            int totalMarks,
            BigDecimal percentage,
            boolean passed
    ) {
    }
}
