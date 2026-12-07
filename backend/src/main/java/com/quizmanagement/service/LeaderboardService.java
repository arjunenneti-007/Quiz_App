package com.quizmanagement.service;

import com.quizmanagement.dto.phase9.LeaderboardEntryDto;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.entity.Result;
import com.quizmanagement.enums.EvaluationStatus;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.exception.ForbiddenException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.QuizRepository;
import com.quizmanagement.repository.ResultRepository;
import com.quizmanagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final QuizRepository quizRepository;
    private final ResultRepository resultRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<LeaderboardEntryDto> getQuizLeaderboard(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));

        boolean isPrivileged = currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN)
                || (currentUser.getRoleNames().contains(RoleName.FACULTY)
                && quiz.getFaculty().getId().equals(currentUser.getId()));

        if (!isPrivileged) {
            if (!quiz.isLeaderboardEnabled()) {
                throw new ForbiddenException("Leaderboard is not enabled for this quiz");
            }
            if (!mapper.isResultVisibleToStudent(quiz)) {
                throw new ForbiddenException("Leaderboard will be available once results are released");
            }
        }

        List<Result> results = resultRepository.findAllByQuizId(quizId).stream()
                .filter(r -> r.getEvaluationStatus() == EvaluationStatus.FINAL)
                .sorted(Comparator
                        .comparing(Result::getObtainedMarks, Comparator.reverseOrder())
                        .thenComparingInt(r -> r.getAttempt().getTimeTakenSeconds())
                        .thenComparing(Result::getCalculatedAt))
                .toList();

        // Keep best attempt per student
        Map<Long, Result> bestByStudent = new LinkedHashMap<>();
        for (Result r : results) {
            bestByStudent.putIfAbsent(r.getAttempt().getStudent().getId(), r);
        }

        List<LeaderboardEntryDto> entries = new ArrayList<>();
        int rank = 1;
        for (Result r : bestByStudent.values()) {
            boolean anon = !isPrivileged && quiz.isLeaderboardAnonymous()
                    && !r.getAttempt().getStudent().getId().equals(currentUser.getId());
            String name = anon ? "Student #" + rank : r.getAttempt().getStudent().getFullName();
            entries.add(new LeaderboardEntryDto(
                    rank++,
                    r.getAttempt().getStudent().getId(),
                    name,
                    r.getObtainedMarks(),
                    r.getTotalMarks(),
                    r.getPercentage(),
                    r.getAttempt().getTimeTakenSeconds()
            ));
        }
        return entries;
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntryDto> getOverallLeaderboard(CustomUserDetails currentUser) {
        List<Result> allFinal = resultRepository.findAll().stream()
                .filter(r -> r.getEvaluationStatus() == EvaluationStatus.FINAL)
                .filter(r -> currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN)
                        || currentUser.getRoleNames().contains(RoleName.FACULTY)
                        || mapper.isResultVisibleToStudent(r.getAttempt().getQuiz()))
                .toList();

        Map<Long, List<Result>> byStudent = new HashMap<>();
        for (Result r : allFinal) {
            byStudent.computeIfAbsent(r.getAttempt().getStudent().getId(), k -> new ArrayList<>()).add(r);
        }

        record Agg(Long studentId, String name, BigDecimal totalMarksObtained, int totalMax, BigDecimal avgPct, int totalTime) {}

        List<Agg> aggs = byStudent.entrySet().stream()
                .map(e -> {
                    List<Result> list = e.getValue();
                    String name = list.getFirst().getAttempt().getStudent().getFullName();
                    BigDecimal obtained = list.stream().map(Result::getObtainedMarks).reduce(BigDecimal.ZERO, BigDecimal::add);
                    int max = list.stream().mapToInt(Result::getTotalMarks).sum();
                    BigDecimal avgPct = list.stream().map(Result::getPercentage).reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP);
                    int time = list.stream().mapToInt(r -> r.getAttempt().getTimeTakenSeconds()).sum();
                    return new Agg(e.getKey(), name, obtained, max, avgPct, time);
                })
                .sorted(Comparator
                        .comparing(Agg::avgPct, Comparator.reverseOrder())
                        .thenComparing(Agg::totalMarksObtained, Comparator.reverseOrder())
                        .thenComparingInt(Agg::totalTime))
                .limit(50)
                .toList();

        List<LeaderboardEntryDto> out = new ArrayList<>();
        int rank = 1;
        for (Agg a : aggs) {
            out.add(new LeaderboardEntryDto(rank++, a.studentId(), a.name(), a.totalMarksObtained(), a.totalMax(), a.avgPct(), a.totalTime()));
        }
        return out;
    }
}
