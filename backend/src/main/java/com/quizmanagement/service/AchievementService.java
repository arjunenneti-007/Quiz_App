package com.quizmanagement.service;

import com.quizmanagement.dto.phase9.AchievementDto;
import com.quizmanagement.entity.Achievement;
import com.quizmanagement.entity.Result;
import com.quizmanagement.entity.User;
import com.quizmanagement.enums.EvaluationStatus;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.AchievementRepository;
import com.quizmanagement.repository.ResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AchievementService {

    private final AchievementRepository achievementRepository;
    private final ResultRepository resultRepository;
    private final EntityMapper mapper;

    @Transactional
    public void evaluateAndAward(User student, Result latestResult) {
        if (latestResult.getEvaluationStatus() != EvaluationStatus.FINAL) {
            return;
        }
        List<Result> completed = resultRepository.findAllByStudentIdOrderByCalculatedAtAsc(student.getId())
                .stream()
                .filter(r -> r.getEvaluationStatus() == EvaluationStatus.FINAL)
                .toList();

        if (!completed.isEmpty()) {
            awardIfNew(student, "FIRST_QUIZ", "First Quiz Completed", "Completed your first quiz assessment.");
        }
        if (completed.size() >= 5) {
            awardIfNew(student, "FIVE_QUIZZES", "Consistent Learner", "Completed 5 or more quiz assessments.");
        }
        if (latestResult.getPercentage().compareTo(new BigDecimal("90.00")) >= 0) {
            awardIfNew(student, "HIGH_SCORER_90", "Honor Roll (90%+)", "Achieved 90% or higher on a quiz.");
        }
        if (latestResult.getPercentage().compareTo(new BigDecimal("100.00")) == 0) {
            awardIfNew(student, "PERFECT_SCORE", "Perfect Score", "Achieved a 100% score on a quiz.");
        }
    }

    @Transactional(readOnly = true)
    public List<AchievementDto> listForStudent(Long studentId) {
        return achievementRepository.findByStudentIdOrderByEarnedAtDesc(studentId).stream()
                .map(mapper::toAchievementDto)
                .toList();
    }

    private void awardIfNew(User student, String code, String title, String description) {
        if (!achievementRepository.existsByStudentIdAndCode(student.getId(), code)) {
            achievementRepository.save(Achievement.builder()
                    .student(student)
                    .code(code)
                    .title(title)
                    .description(description)
                    .earnedAt(LocalDateTime.now())
                    .build());
        }
    }
}
