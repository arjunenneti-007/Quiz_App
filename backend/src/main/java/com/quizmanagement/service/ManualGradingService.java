package com.quizmanagement.service;

import com.quizmanagement.dto.attempt.ResultDto;
import com.quizmanagement.dto.faculty.ManualGradeRequest;
import com.quizmanagement.dto.faculty.PendingGradingItemDto;
import com.quizmanagement.entity.*;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.evaluation.EvaluationEngineService;
import com.quizmanagement.exception.BadRequestException;
import com.quizmanagement.exception.ForbiddenException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.AttemptAnswerRepository;
import com.quizmanagement.repository.GradingAuditLogRepository;
import com.quizmanagement.repository.UserRepository;
import com.quizmanagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ManualGradingService {

    private final AttemptAnswerRepository answerRepository;
    private final GradingAuditLogRepository gradingAuditLogRepository;
    private final UserRepository userRepository;
    private final EvaluationEngineService evaluationEngineService;
    private final AchievementService achievementService;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<PendingGradingItemDto> listPendingForFaculty(CustomUserDetails currentUser) {
        return answerRepository.findPendingManualGradingByFacultyId(currentUser.getId())
                .stream()
                .map(aa -> {
                    QuizAttempt attempt = aa.getAttempt();
                    Question q = aa.getQuestion();
                    return new PendingGradingItemDto(
                            aa.getId(),
                            attempt.getId(),
                            attempt.getQuiz().getId(),
                            attempt.getQuiz().getTitle(),
                            attempt.getStudent().getId(),
                            attempt.getStudent().getFullName(),
                            attempt.getStudent().getEmail(),
                            q.getId(),
                            q.getQuestionText(),
                            q.getQuestionType(),
                            q.getMarks(),
                            aa.getTextAnswer(),
                            aa.getManualMarksAwarded(),
                            aa.getFacultyFeedback(),
                            attempt.getSubmittedAt()
                    );
                })
                .toList();
    }

    @Transactional
    public ResultDto gradeAnswer(Long answerId, ManualGradeRequest request, CustomUserDetails currentUser) {
        AttemptAnswer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt answer not found"));
        QuizAttempt attempt = answer.getAttempt();
        Quiz quiz = attempt.getQuiz();

        if (!currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN)
                && !quiz.getFaculty().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to grade answers for another faculty's quiz");
        }

        int maxMarks = answer.getQuestion().getMarks();
        if (request.marks().compareTo(BigDecimal.ZERO) < 0
                || request.marks().compareTo(BigDecimal.valueOf(maxMarks)) > 0) {
            throw new BadRequestException("Marks must be between 0 and " + maxMarks);
        }

        User grader = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Grader not found"));

        BigDecimal prevMarks = answer.getManualMarksAwarded();
        answer.setManualMarksAwarded(request.marks());
        answer.setFacultyFeedback(request.feedback());
        answer.setNeedsManualGrading(false);
        answer.setGradedByUser(grader);
        answer.setGradedAt(LocalDateTime.now());
        answerRepository.save(answer);

        gradingAuditLogRepository.save(GradingAuditLog.builder()
                .attemptAnswer(answer)
                .grader(grader)
                .previousMarks(prevMarks)
                .newMarks(request.marks())
                .feedback(request.feedback())
                .build());

        Result recalculated = evaluationEngineService.evaluateAttempt(attempt);
        achievementService.evaluateAndAward(attempt.getStudent(), recalculated);
        return mapper.toResultDto(recalculated, true);
    }
}
