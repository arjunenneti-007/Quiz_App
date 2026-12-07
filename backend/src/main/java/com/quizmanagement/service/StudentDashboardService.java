package com.quizmanagement.service;

import com.quizmanagement.dto.attempt.AttemptSummaryDto;
import com.quizmanagement.dto.attempt.ResultDto;
import com.quizmanagement.dto.quiz.QuizSummaryDto;
import com.quizmanagement.dto.student.StudentAnalyticsDto;
import com.quizmanagement.dto.student.StudentDashboardDto;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.entity.QuizAttempt;
import com.quizmanagement.entity.Result;
import com.quizmanagement.enums.AttemptStatus;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.QuizAttemptRepository;
import com.quizmanagement.repository.QuizRepository;
import com.quizmanagement.repository.ResultRepository;
import com.quizmanagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class StudentDashboardService {

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final ResultRepository resultRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public StudentDashboardDto getDashboard(CustomUserDetails currentUser) {
        String domain = extractDomain(currentUser.getEmail());
        List<Quiz> published = quizRepository
                .searchPublishedForStudent(domain, null, null, PageRequest.of(0, 100))
                .getContent();

        List<QuizSummaryDto> upcomingQuizzes = published.stream()
                .filter(q -> "UPCOMING".equals(mapper.computeAvailabilityStatus(q)))
                .limit(5)
                .map(q -> mapper.toQuizSummary(q, 0, attemptRepository.countByQuizIdAndStudentId(q.getId(), currentUser.getId())))
                .toList();

        List<QuizAttempt> allAttempts = attemptRepository.findByStudentIdOrderByStartedAtDesc(currentUser.getId());
        long completedCount = allAttempts.stream()
                .filter(a -> a.getStatus() != AttemptStatus.IN_PROGRESS)
                .count();

        List<AttemptSummaryDto> recentActivity = allAttempts.stream()
                .limit(5)
                .map(a -> mapper.toAttemptSummary(a, false))
                .toList();

        List<Result> releasedResults = resultRepository.findAllByStudentIdOrderByCalculatedAtAsc(currentUser.getId())
                .stream()
                .filter(r -> mapper.isResultVisibleToStudent(r.getAttempt().getQuiz()))
                .toList();

        BigDecimal avgPct = BigDecimal.ZERO;
        if (!releasedResults.isEmpty()) {
            BigDecimal sum = releasedResults.stream()
                    .map(Result::getPercentage)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            avgPct = sum.divide(BigDecimal.valueOf(releasedResults.size()), 2, RoundingMode.HALF_UP);
        }

        List<ResultDto> recentResults = releasedResults.stream()
                .sorted((a, b) -> b.getCalculatedAt().compareTo(a.getCalculatedAt()))
                .limit(5)
                .map(r -> mapper.toResultDto(r, true))
                .toList();

        long activeNowCount = published.stream()
                .filter(q -> "ACTIVE".equals(mapper.computeAvailabilityStatus(q)))
                .count();

        return new StudentDashboardDto(
                activeNowCount,
                upcomingQuizzes.size(),
                allAttempts.size(),
                completedCount,
                avgPct,
                upcomingQuizzes,
                recentActivity,
                recentResults
        );
    }

    @Transactional(readOnly = true)
    public StudentAnalyticsDto getAnalytics(CustomUserDetails currentUser) {
        List<Result> released = resultRepository.findAllByStudentIdOrderByCalculatedAtAsc(currentUser.getId())
                .stream()
                .filter(r -> mapper.isResultVisibleToStudent(r.getAttempt().getQuiz()))
                .toList();

        if (released.isEmpty()) {
            return new StudentAnalyticsDto(0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, List.of(), List.of());
        }

        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal max = released.getFirst().getPercentage();
        BigDecimal min = released.getFirst().getPercentage();

        for (Result r : released) {
            BigDecimal pct = r.getPercentage();
            sum = sum.add(pct);
            if (pct.compareTo(max) > 0) max = pct;
            if (pct.compareTo(min) < 0) min = pct;
        }

        BigDecimal avg = sum.divide(BigDecimal.valueOf(released.size()), 2, RoundingMode.HALF_UP);

        List<StudentAnalyticsDto.ScoreTrendPoint> trend = released.stream()
                .map(r -> new StudentAnalyticsDto.ScoreTrendPoint(
                        r.getAttempt().getQuiz().getTitle(),
                        r.getPercentage(),
                        r.getCalculatedAt()
                ))
                .toList();

        List<StudentAnalyticsDto.QuizPerformanceItem> items = released.stream()
                .map(r -> new StudentAnalyticsDto.QuizPerformanceItem(
                        r.getAttempt().getQuiz().getId(),
                        r.getAttempt().getQuiz().getTitle(),
                        r.getObtainedMarks(),
                        r.getTotalMarks(),
                        r.getPercentage(),
                        r.isPassed()
                ))
                .toList();

        return new StudentAnalyticsDto(released.size(), avg, max, min, trend, items);
    }

    private String extractDomain(String email) {
        int idx = email.lastIndexOf('@');
        return idx >= 0 ? email.substring(idx + 1).toLowerCase(Locale.ROOT) : "";
    }
}
