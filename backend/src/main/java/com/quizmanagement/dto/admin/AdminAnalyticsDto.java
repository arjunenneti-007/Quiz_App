package com.quizmanagement.dto.admin;

import java.math.BigDecimal;
import java.util.List;

public record AdminAnalyticsDto(
        long totalStudents,
        long totalFaculty,
        long totalQuizzes,
        long totalAttempts,
        long completedAttempts,
        BigDecimal completionRatePercentage,
        BigDecimal overallAveragePercentage,
        List<DepartmentStat> departmentStats,
        List<QuizPerformanceStat> topQuizzes
) {
    public record DepartmentStat(
            String department,
            long facultyCount,
            long quizCount
    ) {
    }

    public record QuizPerformanceStat(
            Long quizId,
            String quizTitle,
            String facultyName,
            long attemptCount,
            BigDecimal averagePercentage
    ) {
    }
}
