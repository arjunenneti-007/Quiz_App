package com.quizmanagement.service;

import com.quizmanagement.dto.attempt.AttemptSummaryDto;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.dto.faculty.FacultyAnalyticsDto;
import com.quizmanagement.dto.faculty.FacultyDashboardDto;
import com.quizmanagement.dto.faculty.FacultyQuizMonitoringDto;
import com.quizmanagement.dto.quiz.QuizSummaryDto;
import com.quizmanagement.entity.*;
import com.quizmanagement.enums.AttemptStatus;
import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.exception.ForbiddenException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.*;
import com.quizmanagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FacultyDashboardService {

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final AttemptAnswerRepository answerRepository;
    private final ResultRepository resultRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public FacultyDashboardDto getDashboard(CustomUserDetails currentUser) {
        List<Quiz> myQuizzes = quizRepository.findByFacultyId(currentUser.getId());
        long published = myQuizzes.stream().filter(q -> q.getStatus() == QuizStatus.PUBLISHED).count();
        long draft = myQuizzes.stream().filter(q -> q.getStatus() == QuizStatus.DRAFT).count();
        long closedOrArchived = myQuizzes.stream()
                .filter(q -> q.getStatus() == QuizStatus.CLOSED || q.getStatus() == QuizStatus.ARCHIVED)
                .count();
        long activeNow = myQuizzes.stream()
                .filter(q -> "ACTIVE".equals(mapper.computeAvailabilityStatus(q)))
                .count();

        long totalAttempts = myQuizzes.stream()
                .mapToLong(q -> attemptRepository.countByQuizId(q.getId()))
                .sum();

        List<Result> results = resultRepository.findAllByFacultyIdList(currentUser.getId());
        BigDecimal avgPct = BigDecimal.ZERO;
        if (!results.isEmpty()) {
            BigDecimal sum = results.stream().map(Result::getPercentage).reduce(BigDecimal.ZERO, BigDecimal::add);
            avgPct = sum.divide(BigDecimal.valueOf(results.size()), 2, RoundingMode.HALF_UP);
        }

        List<QuizSummaryDto> recentQuizzes = myQuizzes.stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(5)
                .map(q -> mapper.toQuizSummary(q, attemptRepository.countByQuizId(q.getId()), 0))
                .toList();

        List<AttemptSummaryDto> recentAttempts = attemptRepository
                .findAllByFacultyId(currentUser.getId(), PageRequest.of(0, 5))
                .getContent()
                .stream()
                .map(a -> mapper.toAttemptSummary(a, true))
                .toList();

        return new FacultyDashboardDto(
                myQuizzes.size(),
                published,
                draft,
                closedOrArchived,
                activeNow,
                totalAttempts,
                avgPct,
                recentQuizzes,
                recentAttempts
        );
    }

    @Transactional(readOnly = true)
    public List<FacultyQuizMonitoringDto> getMonitoring(CustomUserDetails currentUser) {
        return quizRepository.findByFacultyId(currentUser.getId()).stream()
                .filter(q -> q.getStatus() == QuizStatus.PUBLISHED || q.getStatus() == QuizStatus.CLOSED)
                .map(q -> new FacultyQuizMonitoringDto(
                        q.getId(),
                        q.getTitle(),
                        q.getSubject(),
                        q.getStatus(),
                        q.getStartAt(),
                        q.getEndAt(),
                        attemptRepository.countByQuizId(q.getId()),
                        attemptRepository.countByQuizIdAndStatus(q.getId(), AttemptStatus.IN_PROGRESS),
                        attemptRepository.countByQuizIdAndStatus(q.getId(), AttemptStatus.SUBMITTED),
                        attemptRepository.countByQuizIdAndStatus(q.getId(), AttemptStatus.AUTO_SUBMITTED)
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public PagedResponse<AttemptSummaryDto> listAttempts(
            CustomUserDetails currentUser,
            Long quizId,
            AttemptStatus status,
            Pageable pageable
    ) {
        if (quizId != null) {
            Quiz quiz = quizRepository.findById(quizId)
                    .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
            if (!currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN)
                    && !quiz.getFaculty().getId().equals(currentUser.getId())) {
                throw new ForbiddenException("You do not have permission to view attempts for this quiz");
            }
        }
        Page<AttemptSummaryDto> page = attemptRepository
                .searchByFaculty(currentUser.getId(), quizId, status, pageable)
                .map(a -> mapper.toAttemptSummary(a, true));
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public FacultyAnalyticsDto getAnalytics(CustomUserDetails currentUser) {
        List<Quiz> myQuizzes = quizRepository.findByFacultyId(currentUser.getId());
        List<Result> allResults = resultRepository.findAllByFacultyIdList(currentUser.getId());

        BigDecimal overallAvg = BigDecimal.ZERO;
        BigDecimal passPct = BigDecimal.ZERO;
        BigDecimal failPct = BigDecimal.ZERO;

        if (!allResults.isEmpty()) {
            BigDecimal sum = allResults.stream().map(Result::getPercentage).reduce(BigDecimal.ZERO, BigDecimal::add);
            overallAvg = sum.divide(BigDecimal.valueOf(allResults.size()), 2, RoundingMode.HALF_UP);
            long passed = allResults.stream().filter(Result::isPassed).count();
            passPct = BigDecimal.valueOf(passed * 100.0 / allResults.size()).setScale(2, RoundingMode.HALF_UP);
            failPct = BigDecimal.valueOf(100).subtract(passPct).setScale(2, RoundingMode.HALF_UP);
        }

        List<FacultyAnalyticsDto.QuizAnalyticsItem> breakdown = new ArrayList<>();
        Map<Long, long[]> questionMissMap = new HashMap<>();
        Map<Long, Question> questionRefMap = new HashMap<>();

        for (Quiz quiz : myQuizzes) {
            long totalAttempts = attemptRepository.countByQuizId(quiz.getId());
            List<Result> quizResults = resultRepository.findAllByQuizId(quiz.getId());
            BigDecimal avg = BigDecimal.ZERO;
            BigDecimal max = BigDecimal.ZERO;
            BigDecimal min = BigDecimal.ZERO;
            BigDecimal qPassPct = BigDecimal.ZERO;

            if (!quizResults.isEmpty()) {
                BigDecimal qSum = BigDecimal.ZERO;
                max = quizResults.getFirst().getPercentage();
                min = quizResults.getFirst().getPercentage();
                long qPassed = 0;
                for (Result r : quizResults) {
                    qSum = qSum.add(r.getPercentage());
                    if (r.getPercentage().compareTo(max) > 0) max = r.getPercentage();
                    if (r.getPercentage().compareTo(min) < 0) min = r.getPercentage();
                    if (r.isPassed()) qPassed++;
                }
                avg = qSum.divide(BigDecimal.valueOf(quizResults.size()), 2, RoundingMode.HALF_UP);
                qPassPct = BigDecimal.valueOf(qPassed * 100.0 / quizResults.size()).setScale(2, RoundingMode.HALF_UP);
            }

            breakdown.add(new FacultyAnalyticsDto.QuizAnalyticsItem(
                    quiz.getId(), quiz.getTitle(), totalAttempts, quizResults.size(), avg, max, min, qPassPct
            ));

            for (QuizAttempt attempt : attemptRepository.findByQuizId(quiz.getId())) {
                if (attempt.getStatus() == AttemptStatus.IN_PROGRESS) continue;
                for (AttemptAnswer ans : answerRepository.findByAttemptId(attempt.getId())) {
                    Question q = ans.getQuestion();
                    questionRefMap.putIfAbsent(q.getId(), q);
                    long[] counts = questionMissMap.computeIfAbsent(q.getId(), k -> new long[2]);
                    counts[0]++;
                    if (ans.getSelectedOption() == null || !ans.getSelectedOption().isCorrect()) {
                        counts[1]++;
                    }
                }
            }
        }

        List<FacultyAnalyticsDto.QuestionMissStat> missedStats = questionMissMap.entrySet().stream()
                .map(entry -> {
                    Question q = questionRefMap.get(entry.getKey());
                    long total = entry.getValue()[0];
                    long wrong = entry.getValue()[1];
                    BigDecimal rate = total > 0
                            ? BigDecimal.valueOf(wrong * 100.0 / total).setScale(2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    return new FacultyAnalyticsDto.QuestionMissStat(
                            q.getId(), q.getQuiz().getId(), q.getQuiz().getTitle(), q.getQuestionText(), total, wrong, rate
                    );
                })
                .sorted((a, b) -> b.missRatePercentage().compareTo(a.missRatePercentage()))
                .limit(10)
                .toList();

        return new FacultyAnalyticsDto(
                myQuizzes.size(),
                allResults.size(),
                overallAvg,
                passPct,
                failPct,
                breakdown,
                missedStats
        );
    }

    @Transactional(readOnly = true)
    public String exportQuizResultsCsv(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        if (!currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN)
                && !quiz.getFaculty().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to export results for this quiz");
        }

        List<Result> results = resultRepository.findAllByQuizId(quizId);
        StringBuilder sb = new StringBuilder();
        sb.append("Student Name,Student Email,Attempt Number,Obtained Marks,Total Marks,Percentage,Passed,Time Taken (s),Calculated At\n");
        for (Result r : results) {
            QuizAttempt a = r.getAttempt();
            sb.append(escapeCsv(a.getStudent().getFullName())).append(',')
                    .append(escapeCsv(a.getStudent().getEmail())).append(',')
                    .append(a.getAttemptNumber()).append(',')
                    .append(r.getObtainedMarks()).append(',')
                    .append(r.getTotalMarks()).append(',')
                    .append(r.getPercentage()).append(',')
                    .append(r.isPassed() ? "PASS" : "FAIL").append(',')
                    .append(a.getTimeTakenSeconds()).append(',')
                    .append(r.getCalculatedAt()).append('\n');
        }
        return sb.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
