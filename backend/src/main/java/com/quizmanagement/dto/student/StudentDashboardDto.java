package com.quizmanagement.dto.student;

import com.quizmanagement.dto.attempt.AttemptSummaryDto;
import com.quizmanagement.dto.attempt.ResultDto;
import com.quizmanagement.dto.quiz.QuizSummaryDto;

import java.math.BigDecimal;
import java.util.List;

public record StudentDashboardDto(
        long totalAvailableQuizzes,
        long upcomingQuizzesCount,
        long totalAttempts,
        long completedAttempts,
        BigDecimal averagePercentage,
        List<QuizSummaryDto> upcomingQuizzes,
        List<AttemptSummaryDto> recentActivity,
        List<ResultDto> recentResults
) {
}
