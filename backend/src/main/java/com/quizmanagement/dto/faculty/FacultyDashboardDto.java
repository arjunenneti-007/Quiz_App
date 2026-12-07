package com.quizmanagement.dto.faculty;

import com.quizmanagement.dto.attempt.AttemptSummaryDto;
import com.quizmanagement.dto.quiz.QuizSummaryDto;

import java.math.BigDecimal;
import java.util.List;

public record FacultyDashboardDto(
        long totalQuizzes,
        long publishedQuizzes,
        long draftQuizzes,
        long closedOrArchivedQuizzes,
        long activeQuizzesNow,
        long totalStudentAttempts,
        BigDecimal averageStudentPercentage,
        List<QuizSummaryDto> recentQuizzes,
        List<AttemptSummaryDto> recentAttempts
) {
}
