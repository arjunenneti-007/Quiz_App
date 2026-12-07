package com.quizmanagement.service;

import com.quizmanagement.dto.attempt.*;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.entity.*;
import com.quizmanagement.enums.AttemptStatus;
import com.quizmanagement.enums.EvaluationStatus;
import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.evaluation.EvaluationEngineService;
import com.quizmanagement.exception.BadRequestException;
import com.quizmanagement.exception.ForbiddenException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.*;
import com.quizmanagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttemptService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final AttemptAnswerRepository answerRepository;
    private final UserRepository userRepository;
    private final EvaluationEngineService evaluationEngineService;
    private final AchievementService achievementService;
    private final EntityMapper mapper;

    @Transactional
    public AttemptDto startOrResumeAttempt(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));

        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            throw new BadRequestException("Quiz is not published");
        }

        if (quiz.getAudienceDomain() != null && !quiz.getAudienceDomain().isBlank()) {
            String studentDomain = extractDomain(currentUser.getEmail());
            if (!quiz.getAudienceDomain().equalsIgnoreCase(studentDomain)) {
                throw new ForbiddenException("This quiz is restricted to " + quiz.getAudienceDomain());
            }
        }

        LocalDateTime now = LocalDateTime.now();

        Optional<QuizAttempt> activeOpt = attemptRepository
                .findFirstByQuizIdAndStudentIdAndStatusOrderByAttemptNumberDesc(
                        quizId, currentUser.getId(), AttemptStatus.IN_PROGRESS);

        if (activeOpt.isPresent()) {
            QuizAttempt active = activeOpt.get();
            if (now.isAfter(active.getExpiresAt())) {
                finalizeAttempt(active, null, AttemptStatus.AUTO_SUBMITTED);
            } else {
                List<Question> questions = questionRepository.findByQuizIdOrderByDisplayOrderAsc(quizId);
                List<AttemptAnswer> savedAnswers = answerRepository.findByAttemptId(active.getId());
                return mapper.toAttemptDto(active, questions, savedAnswers);
            }
        }

        if (quiz.getStartAt() != null && now.isBefore(quiz.getStartAt())) {
            throw new BadRequestException("Quiz has not started yet");
        }
        if (quiz.getEndAt() != null && now.isAfter(quiz.getEndAt())) {
            throw new BadRequestException("Quiz window has closed");
        }

        long existingCount = attemptRepository.countByQuizIdAndStudentId(quizId, currentUser.getId());
        if (existingCount >= quiz.getMaxAttempts()) {
            throw new BadRequestException("Maximum allowed attempts reached for this quiz");
        }

        User student = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        LocalDateTime expiresAt = now.plusMinutes(quiz.getDurationMinutes());
        if (quiz.getEndAt() != null && quiz.getEndAt().isBefore(expiresAt)) {
            expiresAt = quiz.getEndAt();
        }

        QuizAttempt attempt = QuizAttempt.builder()
                .quiz(quiz)
                .student(student)
                .attemptNumber((int) existingCount + 1)
                .startedAt(now)
                .expiresAt(expiresAt)
                .status(AttemptStatus.IN_PROGRESS)
                .build();

        QuizAttempt saved = attemptRepository.save(attempt);
        List<Question> questions = questionRepository.findByQuizIdOrderByDisplayOrderAsc(quizId);
        return mapper.toAttemptDto(saved, questions, List.of());
    }

    @Transactional
    public AttemptDto getAttempt(Long attemptId, CustomUserDetails currentUser) {
        QuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found"));
        assertCanAccessAttempt(attempt, currentUser);

        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS && LocalDateTime.now().isAfter(attempt.getExpiresAt())) {
            finalizeAttempt(attempt, null, AttemptStatus.AUTO_SUBMITTED);
        }

        List<Question> questions = questionRepository.findByQuizIdOrderByDisplayOrderAsc(attempt.getQuiz().getId());
        List<AttemptAnswer> savedAnswers = answerRepository.findByAttemptId(attemptId);
        return mapper.toAttemptDto(attempt, questions, savedAnswers);
    }

    @Transactional
    public SavedAnswerDto saveAnswer(Long attemptId, SubmitAnswerRequest request, CustomUserDetails currentUser) {
        QuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found"));

        if (!attempt.getStudent().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You can only save answers for your own quiz attempt");
        }
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException("Cannot modify answers after submission");
        }
        if (LocalDateTime.now().isAfter(attempt.getExpiresAt())) {
            finalizeAttempt(attempt, null, AttemptStatus.AUTO_SUBMITTED);
            throw new BadRequestException("Quiz time has expired and your attempt has been auto-submitted");
        }

        Question question = questionRepository.findById(request.questionId())
                .orElseThrow(() -> new BadRequestException("Question not found"));
        if (!question.getQuiz().getId().equals(attempt.getQuiz().getId())) {
            throw new BadRequestException("Question does not belong to this quiz");
        }

        AttemptAnswer saved = upsertAnswer(attempt, question, request, LocalDateTime.now());
        return new SavedAnswerDto(
                saved.getQuestion().getId(),
                saved.getSelectedOption() != null ? saved.getSelectedOption().getId() : null,
                saved.isMarkedForReview(),
                saved.getSelectedOptionIdsJson(),
                saved.getTextAnswer(),
                saved.getStructuredAnswerJson(),
                saved.getManualMarksAwarded(),
                saved.getFacultyFeedback(),
                saved.getAnsweredAt()
        );
    }

    @Transactional
    public ResultDto submitAttempt(Long attemptId, SubmitAttemptRequest request, CustomUserDetails currentUser) {
        QuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found"));

        if (!attempt.getStudent().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You can only submit your own quiz attempt");
        }
        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new BadRequestException("This attempt has already been submitted");
        }

        LocalDateTime now = LocalDateTime.now();
        AttemptStatus finalStatus = now.isAfter(attempt.getExpiresAt())
                ? AttemptStatus.AUTO_SUBMITTED
                : AttemptStatus.SUBMITTED;

        Result result = finalizeAttempt(attempt, request, finalStatus);
        boolean released = mapper.isResultVisibleToStudent(attempt.getQuiz());
        if (!released) {
            return new ResultDto(
                    result.getId(), attempt.getId(), attempt.getQuiz().getId(), attempt.getQuiz().getTitle(),
                    attempt.getStudent().getId(), attempt.getStudent().getFullName(), attempt.getStudent().getEmail(),
                    null, null, null, result.getTotalMarks(), null, false,
                    0, 0, 0, attempt.getTimeTakenSeconds(), false,
                    result.isPendingManualGrading(), EvaluationStatus.PENDING_MANUAL, result.getCalculatedAt()
            );
        }
        return mapper.toResultDto(result, true);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AttemptSummaryDto> listMyAttempts(CustomUserDetails currentUser, Pageable pageable) {
        Page<QuizAttempt> page = attemptRepository.findByStudentIdOrderByStartedAtDesc(currentUser.getId(), pageable);
        return PagedResponse.from(page.map(a -> mapper.toAttemptSummary(a, false)));
    }

    private Result finalizeAttempt(QuizAttempt attempt, SubmitAttemptRequest request, AttemptStatus finalStatus) {
        LocalDateTime now = LocalDateTime.now();
        Quiz quiz = attempt.getQuiz();
        List<Question> questions = questionRepository.findByQuizIdOrderByDisplayOrderAsc(quiz.getId());
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, Function.identity()));

        if (finalStatus == AttemptStatus.SUBMITTED && request != null && request.answers() != null) {
            for (SubmitAnswerRequest ansReq : request.answers()) {
                Question question = questionMap.get(ansReq.questionId());
                if (question == null) {
                    throw new BadRequestException("Question " + ansReq.questionId() + " does not belong to this quiz");
                }
                upsertAnswer(attempt, question, ansReq, now);
            }
        }

        LocalDateTime effectiveSubmitTime = finalStatus == AttemptStatus.AUTO_SUBMITTED && now.isAfter(attempt.getExpiresAt())
                ? attempt.getExpiresAt()
                : now;

        int timeTaken = (int) Math.max(0, Duration.between(attempt.getStartedAt(), effectiveSubmitTime).getSeconds());
        attempt.setSubmittedAt(effectiveSubmitTime);
        attempt.setStatus(finalStatus);
        attempt.setTimeTakenSeconds(timeTaken);
        attemptRepository.save(attempt);

        Result result = evaluationEngineService.evaluateAttempt(attempt);
        achievementService.evaluateAndAward(attempt.getStudent(), result);
        return result;
    }

    private AttemptAnswer upsertAnswer(QuizAttempt attempt, Question question, SubmitAnswerRequest req, LocalDateTime now) {
        QuestionOption selectedOption = null;
        if (req.selectedOptionId() != null) {
            selectedOption = optionRepository.findById(req.selectedOptionId())
                    .orElseThrow(() -> new BadRequestException("Selected option not found"));
            if (!selectedOption.getQuestion().getId().equals(question.getId())) {
                throw new BadRequestException("Selected option does not belong to question " + question.getId());
            }
        }

        AttemptAnswer answer = answerRepository.findByAttemptIdAndQuestionId(attempt.getId(), question.getId())
                .orElse(AttemptAnswer.builder().attempt(attempt).question(question).build());
        answer.setSelectedOption(selectedOption);
        if (req.markedForReview() != null) {
            answer.setMarkedForReview(req.markedForReview());
        }
        if (req.selectedOptionIdsJson() != null) {
            answer.setSelectedOptionIdsJson(req.selectedOptionIdsJson());
        }
        if (req.textAnswer() != null) {
            answer.setTextAnswer(req.textAnswer());
        }
        if (req.structuredAnswerJson() != null) {
            answer.setStructuredAnswerJson(req.structuredAnswerJson());
        }
        answer.setAnsweredAt(now);
        return answerRepository.save(answer);
    }

    private void assertCanAccessAttempt(QuizAttempt attempt, CustomUserDetails currentUser) {
        if (currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN)) {
            return;
        }
        if (currentUser.getRoleNames().contains(RoleName.FACULTY)
                && attempt.getQuiz().getFaculty().getId().equals(currentUser.getId())) {
            return;
        }
        if (!attempt.getStudent().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to access another student's attempt");
        }
    }

    private String extractDomain(String email) {
        int idx = email.lastIndexOf('@');
        return idx >= 0 ? email.substring(idx + 1).toLowerCase(Locale.ROOT) : "";
    }
}
