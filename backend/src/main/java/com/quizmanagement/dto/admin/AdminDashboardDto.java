package com.quizmanagement.dto.admin;

import com.quizmanagement.dto.quiz.QuizSummaryDto;

import java.util.List;

public record AdminDashboardDto(
        long totalStudents,
        long activeStudents,
        long inactiveStudents,
        long totalFaculty,
        long totalQuizzes,
        long publishedQuizzes,
        long draftQuizzes,
        long completedOrArchivedQuizzes,
        long totalAttempts,
        List<QuizSummaryDto> recentQuizzes,
        List<AuditLogDto> recentActivities
) {
}
