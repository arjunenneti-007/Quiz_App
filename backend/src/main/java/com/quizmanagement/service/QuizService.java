package com.quizmanagement.service;

import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.dto.quiz.*;
import com.quizmanagement.entity.Question;
import com.quizmanagement.entity.QuestionOption;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.entity.User;
import com.quizmanagement.enums.AttemptStatus;
import com.quizmanagement.enums.QuestionType;
import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.enums.ResultReleasePolicy;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.exception.BadRequestException;
import com.quizmanagement.exception.ForbiddenException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.QuestionRepository;
import com.quizmanagement.repository.QuizAttemptRepository;
import com.quizmanagement.repository.QuizRepository;
import com.quizmanagement.repository.UserRepository;
import com.quizmanagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final QuizAttemptRepository attemptRepository;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public PagedResponse<QuizSummaryDto> listQuizzes(
            CustomUserDetails currentUser,
            QuizStatus status,
            String subject,
            String search,
            Pageable pageable
    ) {
        String normSubject = (subject != null && !subject.isBlank()) ? subject.trim() : null;
        String normSearch = (search != null && !search.isBlank()) ? search.trim() : null;

        Page<Quiz> page;
        if (hasRole(currentUser, RoleName.SUPER_ADMIN)) {
            page = (status != null)
                    ? quizRepository.findByStatus(status, pageable)
                    : quizRepository.findAll(pageable);
            return PagedResponse.from(page.map(q -> mapper.toQuizSummary(
                    q, attemptRepository.countByQuizId(q.getId()), 0)));
        } else if (hasRole(currentUser, RoleName.FACULTY)) {
            page = quizRepository.searchByFaculty(currentUser.getId(), status, normSubject, normSearch, pageable);
            return PagedResponse.from(page.map(q -> mapper.toQuizSummary(
                    q, attemptRepository.countByQuizId(q.getId()), 0)));
        } else {
            String studentDomain = extractDomain(currentUser.getEmail());
            page = quizRepository.searchPublishedForStudent(studentDomain, normSubject, normSearch, pageable);
            return PagedResponse.from(page.map(q -> mapper.toQuizSummary(
                    q,
                    0,
                    attemptRepository.countByQuizIdAndStudentId(q.getId(), currentUser.getId())
            )));
        }
    }

    @Transactional(readOnly = true)
    public QuizDetailDto getQuizById(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));

        if (hasRole(currentUser, RoleName.SUPER_ADMIN)) {
            return mapper.toQuizDetail(quiz, true, 0);
        }
        if (hasRole(currentUser, RoleName.FACULTY)) {
            if (!quiz.getFaculty().getId().equals(currentUser.getId())) {
                throw new ForbiddenException("You do not have permission to access another faculty member's quiz");
            }
            return mapper.toQuizDetail(quiz, true, 0);
        }

        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            throw new ForbiddenException("This quiz is not currently published");
        }
        if (quiz.getAudienceDomain() != null && !quiz.getAudienceDomain().isBlank()) {
            String studentDomain = extractDomain(currentUser.getEmail());
            if (!quiz.getAudienceDomain().equalsIgnoreCase(studentDomain)) {
                throw new ForbiddenException("This quiz is restricted to " + quiz.getAudienceDomain());
            }
        }
        long used = attemptRepository.countByQuizIdAndStudentId(quizId, currentUser.getId());
        return mapper.toQuizDetail(quiz, false, used);
    }

    @Transactional
    public QuizDetailDto createQuiz(CreateQuizRequest request, CustomUserDetails currentUser) {
        validateSchedule(request.startAt(), request.endAt());
        User faculty = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty user not found"));

        Quiz quiz = Quiz.builder()
                .title(request.title().trim())
                .description(request.description())
                .instructions(request.instructions())
                .subject(normalizeNullable(request.subject()))
                .faculty(faculty)
                .durationMinutes(request.durationMinutes())
                .totalMarks(0)
                .passingMarks(request.passingMarks())
                .startAt(request.startAt())
                .endAt(request.endAt())
                .maxAttempts(request.maxAttempts())
                .negativeMarking(request.negativeMarking())
                .negativeMarkPerWrong(request.negativeMarkPerWrong() != null ? request.negativeMarkPerWrong() : BigDecimal.ZERO)
                .shuffleQuestions(request.shuffleQuestions())
                .shuffleOptions(request.shuffleOptions())
                .resultReleasePolicy(request.resultReleasePolicy() != null
                        ? request.resultReleasePolicy()
                        : ResultReleasePolicy.IMMEDIATE)
                .audienceDomain(normalizeNullable(request.audienceDomain()))
                .leaderboardEnabled(Boolean.TRUE.equals(request.leaderboardEnabled()))
                .leaderboardAnonymous(Boolean.TRUE.equals(request.leaderboardAnonymous()))
                .certificateEnabled(Boolean.TRUE.equals(request.certificateEnabled()))
                .certificateMinPercentage(request.certificateMinPercentage() != null
                        ? request.certificateMinPercentage()
                        : new BigDecimal("60.00"))
                .status(QuizStatus.DRAFT)
                .build();

        Quiz saved = quizRepository.save(quiz);
        auditLogService.record(faculty, "QUIZ_CREATED", "QUIZ", saved.getId(), "Created quiz: " + saved.getTitle());
        return mapper.toQuizDetail(saved, true, 0);
    }

    @Transactional
    public QuizDetailDto updateQuiz(Long quizId, UpdateQuizRequest request, CustomUserDetails currentUser) {
        validateSchedule(request.startAt(), request.endAt());
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        assertOwnershipOrAdmin(quiz, currentUser);

        boolean hasActiveAttempts = attemptRepository.countByQuizIdAndStatus(quizId, AttemptStatus.IN_PROGRESS) > 0;
        if (hasActiveAttempts && (request.durationMinutes() != quiz.getDurationMinutes()
                || request.negativeMarking() != quiz.isNegativeMarking())) {
            throw new BadRequestException("Cannot change duration or negative marking while students have active attempts");
        }

        quiz.setTitle(request.title().trim());
        quiz.setDescription(request.description());
        quiz.setInstructions(request.instructions());
        quiz.setSubject(normalizeNullable(request.subject()));
        quiz.setDurationMinutes(request.durationMinutes());
        quiz.setPassingMarks(request.passingMarks());
        quiz.setStartAt(request.startAt());
        quiz.setEndAt(request.endAt());
        quiz.setMaxAttempts(request.maxAttempts());
        quiz.setNegativeMarking(request.negativeMarking());
        quiz.setNegativeMarkPerWrong(request.negativeMarkPerWrong() != null ? request.negativeMarkPerWrong() : BigDecimal.ZERO);
        quiz.setShuffleQuestions(request.shuffleQuestions());
        quiz.setShuffleOptions(request.shuffleOptions());
        quiz.setAudienceDomain(normalizeNullable(request.audienceDomain()));
        if (request.leaderboardEnabled() != null) quiz.setLeaderboardEnabled(request.leaderboardEnabled());
        if (request.leaderboardAnonymous() != null) quiz.setLeaderboardAnonymous(request.leaderboardAnonymous());
        if (request.certificateEnabled() != null) quiz.setCertificateEnabled(request.certificateEnabled());
        if (request.certificateMinPercentage() != null) quiz.setCertificateMinPercentage(request.certificateMinPercentage());

        if (request.resultReleasePolicy() != null) {
            quiz.setResultReleasePolicy(request.resultReleasePolicy());
        }
        if (request.status() != null) {
            if (request.status() == QuizStatus.PUBLISHED) {
                validatePublishable(quiz);
            }
            quiz.setStatus(request.status());
        }

        Quiz saved = quizRepository.save(quiz);
        auditLogService.record(saved.getFaculty(), "QUIZ_UPDATED", "QUIZ", saved.getId(), "Updated quiz: " + saved.getTitle());
        return mapper.toQuizDetail(saved, true, 0);
    }

    @Transactional
    public QuizDetailDto publishQuiz(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        assertOwnershipOrAdmin(quiz, currentUser);
        validatePublishable(quiz);

        quiz.setStatus(QuizStatus.PUBLISHED);
        if (quiz.getResultReleasePolicy() == ResultReleasePolicy.IMMEDIATE) {
            quiz.setResultsReleased(true);
        }
        Quiz saved = quizRepository.save(quiz);
        auditLogService.record(saved.getFaculty(), "QUIZ_PUBLISHED", "QUIZ", saved.getId(), "Published quiz: " + saved.getTitle());
        return mapper.toQuizDetail(saved, true, 0);
    }

    @Transactional
    public QuizDetailDto archiveQuiz(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        assertOwnershipOrAdmin(quiz, currentUser);

        quiz.setStatus(QuizStatus.ARCHIVED);
        Quiz saved = quizRepository.save(quiz);
        auditLogService.record(saved.getFaculty(), "QUIZ_ARCHIVED", "QUIZ", saved.getId(), "Archived quiz: " + saved.getTitle());
        return mapper.toQuizDetail(saved, true, 0);
    }

    @Transactional
    public QuizDetailDto duplicateQuiz(Long quizId, CustomUserDetails currentUser) {
        Quiz source = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        assertOwnershipOrAdmin(source, currentUser);

        User owner = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Quiz copy = Quiz.builder()
                .title(source.getTitle() + " (Copy)")
                .description(source.getDescription())
                .instructions(source.getInstructions())
                .subject(source.getSubject())
                .faculty(owner)
                .durationMinutes(source.getDurationMinutes())
                .totalMarks(source.getTotalMarks())
                .passingMarks(source.getPassingMarks())
                .maxAttempts(source.getMaxAttempts())
                .negativeMarking(source.isNegativeMarking())
                .negativeMarkPerWrong(source.getNegativeMarkPerWrong())
                .shuffleQuestions(source.isShuffleQuestions())
                .shuffleOptions(source.isShuffleOptions())
                .resultReleasePolicy(source.getResultReleasePolicy())
                .audienceDomain(source.getAudienceDomain())
                .status(QuizStatus.DRAFT)
                .build();

        for (Question sq : source.getQuestions()) {
            Question qCopy = Question.builder()
                    .quiz(copy)
                    .questionText(sq.getQuestionText())
                    .questionType(sq.getQuestionType())
                    .marks(sq.getMarks())
                    .explanation(sq.getExplanation())
                    .displayOrder(sq.getDisplayOrder())
                    .build();
            for (QuestionOption so : sq.getOptions()) {
                qCopy.getOptions().add(QuestionOption.builder()
                        .question(qCopy)
                        .optionText(so.getOptionText())
                        .correct(so.isCorrect())
                        .displayOrder(so.getDisplayOrder())
                        .build());
            }
            copy.getQuestions().add(qCopy);
        }

        Quiz saved = quizRepository.save(copy);
        auditLogService.record(owner, "QUIZ_DUPLICATED", "QUIZ", saved.getId(), "Duplicated from quiz " + source.getId());
        return mapper.toQuizDetail(saved, true, 0);
    }

    @Transactional
    public QuizDetailDto releaseResults(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        assertOwnershipOrAdmin(quiz, currentUser);

        quiz.setResultsReleased(true);
        Quiz saved = quizRepository.save(quiz);
        auditLogService.record(saved.getFaculty(), "RESULTS_RELEASED", "QUIZ", saved.getId(), "Results released for quiz " + saved.getTitle());
        return mapper.toQuizDetail(saved, true, 0);
    }

    @Transactional
    public void deleteQuiz(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        assertOwnershipOrAdmin(quiz, currentUser);

        if (attemptRepository.countByQuizId(quizId) > 0) {
            quiz.setStatus(QuizStatus.ARCHIVED);
            quizRepository.save(quiz);
        } else {
            quizRepository.delete(quiz);
        }
    }

    @Transactional
    public QuestionDto addQuestion(Long quizId, CreateQuestionRequest request, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        assertOwnershipOrAdmin(quiz, currentUser);
        assertNoActiveAttemptsForQuestionEdit(quizId);

        QuestionType qType = request.questionType() != null ? request.questionType() : QuestionType.MCQ;
        boolean optionBased = qType == QuestionType.MCQ || qType == QuestionType.SINGLE_CHOICE
                || qType == QuestionType.MULTIPLE_CHOICE || qType == QuestionType.MULTI_SELECT
                || qType == QuestionType.TRUE_FALSE || qType == QuestionType.IMAGE_BASED;

        if (optionBased) {
            if (request.options() == null || request.options().size() < 2) {
                throw new BadRequestException("At least 2 options are required for choice questions");
            }
            long correctCount = request.options().stream().filter(CreateQuestionRequest.OptionInput::isCorrect).count();
            if (correctCount == 0) {
                throw new BadRequestException("At least one option must be marked as correct");
            }
        }

        int order = request.displayOrder() > 0 ? request.displayOrder() : quiz.getQuestions().size() + 1;
        Question question = Question.builder()
                .quiz(quiz)
                .questionText(request.questionText().trim())
                .questionType(qType)
                .marks(request.marks())
                .explanation(request.explanation())
                .displayOrder(order)
                .difficulty(request.difficulty() != null ? request.difficulty() : com.quizmanagement.enums.DifficultyLevel.MEDIUM)
                .negativeMarks(request.negativeMarks() != null ? request.negativeMarks() : BigDecimal.ZERO)
                .requiredQuestion(request.requiredQuestion() == null || request.requiredQuestion())
                .imageUrl(normalizeNullable(request.imageUrl()))
                .imageAlt(normalizeNullable(request.imageAlt()))
                .partialMarking(Boolean.TRUE.equals(request.partialMarking()))
                .autoEvaluate(request.autoEvaluate() == null || request.autoEvaluate())
                .caseSensitive(Boolean.TRUE.equals(request.caseSensitive()))
                .maxWords(request.maxWords())
                .numericalAnswer(request.numericalAnswer())
                .numericalTolerance(request.numericalTolerance())
                .numericalUnit(normalizeNullable(request.numericalUnit()))
                .questionConfigJson(request.questionConfigJson())
                .build();

        if (request.options() != null) {
            for (CreateQuestionRequest.OptionInput optInput : request.options()) {
                question.getOptions().add(QuestionOption.builder()
                        .question(question)
                        .optionText(optInput.optionText().trim())
                        .correct(optInput.isCorrect())
                        .displayOrder(optInput.displayOrder())
                        .build());
            }
        }

        Question saved = questionRepository.save(question);
        recalculateTotalMarks(quiz);
        return mapper.toQuestionDto(saved, true);
    }

    @Transactional
    public QuestionDto updateQuestion(Long questionId, UpdateQuestionRequest request, CustomUserDetails currentUser) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        Quiz quiz = question.getQuiz();
        assertOwnershipOrAdmin(quiz, currentUser);
        assertNoActiveAttemptsForQuestionEdit(quiz.getId());

        QuestionType qType = request.questionType() != null ? request.questionType() : QuestionType.MCQ;
        boolean optionBased = qType == QuestionType.MCQ || qType == QuestionType.SINGLE_CHOICE
                || qType == QuestionType.MULTIPLE_CHOICE || qType == QuestionType.MULTI_SELECT
                || qType == QuestionType.TRUE_FALSE || qType == QuestionType.IMAGE_BASED;

        if (optionBased) {
            if (request.options() == null || request.options().size() < 2) {
                throw new BadRequestException("At least 2 options are required for choice questions");
            }
            long correctCount = request.options().stream().filter(CreateQuestionRequest.OptionInput::isCorrect).count();
            if (correctCount == 0) {
                throw new BadRequestException("At least one option must be marked as correct");
            }
        }

        question.setQuestionText(request.questionText().trim());
        question.setQuestionType(qType);
        question.setMarks(request.marks());
        question.setExplanation(request.explanation());
        question.setDisplayOrder(request.displayOrder());
        if (request.difficulty() != null) question.setDifficulty(request.difficulty());
        if (request.negativeMarks() != null) question.setNegativeMarks(request.negativeMarks());
        if (request.requiredQuestion() != null) question.setRequiredQuestion(request.requiredQuestion());
        question.setImageUrl(normalizeNullable(request.imageUrl()));
        question.setImageAlt(normalizeNullable(request.imageAlt()));
        if (request.partialMarking() != null) question.setPartialMarking(request.partialMarking());
        if (request.autoEvaluate() != null) question.setAutoEvaluate(request.autoEvaluate());
        if (request.caseSensitive() != null) question.setCaseSensitive(request.caseSensitive());
        question.setMaxWords(request.maxWords());
        question.setNumericalAnswer(request.numericalAnswer());
        question.setNumericalTolerance(request.numericalTolerance());
        question.setNumericalUnit(normalizeNullable(request.numericalUnit()));
        question.setQuestionConfigJson(request.questionConfigJson());

        question.getOptions().clear();
        if (request.options() != null) {
            for (CreateQuestionRequest.OptionInput optInput : request.options()) {
                question.getOptions().add(QuestionOption.builder()
                        .question(question)
                        .optionText(optInput.optionText().trim())
                        .correct(optInput.isCorrect())
                        .displayOrder(optInput.displayOrder())
                        .build());
            }
        }

        Question saved = questionRepository.save(question);
        recalculateTotalMarks(quiz);
        return mapper.toQuestionDto(saved, true);
    }

    @Transactional
    public void deleteQuestion(Long questionId, CustomUserDetails currentUser) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        Quiz quiz = question.getQuiz();
        assertOwnershipOrAdmin(quiz, currentUser);
        assertNoActiveAttemptsForQuestionEdit(quiz.getId());

        quiz.getQuestions().remove(question);
        questionRepository.delete(question);
        recalculateTotalMarks(quiz);
    }

    @Transactional
    public List<QuestionDto> reorderQuestions(Long quizId, ReorderQuestionsRequest request, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        assertOwnershipOrAdmin(quiz, currentUser);

        List<Question> existing = questionRepository.findByQuizIdOrderByDisplayOrderAsc(quizId);
        Map<Long, Question> byId = existing.stream().collect(Collectors.toMap(Question::getId, Function.identity()));

        int order = 1;
        for (Long qId : request.questionIds()) {
            Question q = byId.get(qId);
            if (q == null) {
                throw new BadRequestException("Question " + qId + " does not belong to quiz " + quizId);
            }
            q.setDisplayOrder(order++);
        }
        questionRepository.saveAll(existing);

        return questionRepository.findByQuizIdOrderByDisplayOrderAsc(quizId).stream()
                .map(q -> mapper.toQuestionDto(q, true))
                .toList();
    }

    private void validatePublishable(Quiz quiz) {
        List<Question> questions = questionRepository.findByQuizIdOrderByDisplayOrderAsc(quiz.getId());
        if (questions.isEmpty()) {
            throw new BadRequestException("Cannot publish a quiz without at least one question");
        }
        if (quiz.getDurationMinutes() < 1 || quiz.getTotalMarks() < 1) {
            throw new BadRequestException("Quiz must have valid duration and total marks before publishing");
        }
        if (quiz.getPassingMarks() > quiz.getTotalMarks()) {
            throw new BadRequestException("Passing marks cannot exceed total marks");
        }
    }

    private void validateSchedule(java.time.LocalDateTime startAt, java.time.LocalDateTime endAt) {
        if (startAt != null && endAt != null && !endAt.isAfter(startAt)) {
            throw new BadRequestException("End time must be after start time");
        }
    }

    private void assertNoActiveAttemptsForQuestionEdit(Long quizId) {
        if (attemptRepository.countByQuizIdAndStatus(quizId, AttemptStatus.IN_PROGRESS) > 0) {
            throw new BadRequestException("Cannot modify questions while students have active in-progress attempts");
        }
    }

    private void recalculateTotalMarks(Quiz quiz) {
        int total = questionRepository.findByQuizIdOrderByDisplayOrderAsc(quiz.getId()).stream()
                .mapToInt(Question::getMarks)
                .sum();
        quiz.setTotalMarks(total);
        quizRepository.save(quiz);
    }

    private void assertOwnershipOrAdmin(Quiz quiz, CustomUserDetails currentUser) {
        if (hasRole(currentUser, RoleName.SUPER_ADMIN)) {
            return;
        }
        if (!quiz.getFaculty().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to modify another faculty member's quiz");
        }
    }

    private boolean hasRole(CustomUserDetails user, RoleName role) {
        return user.getRoleNames().contains(role);
    }

    private String normalizeNullable(String value) {
        return (value != null && !value.isBlank()) ? value.trim() : null;
    }

    private String extractDomain(String email) {
        int idx = email.lastIndexOf('@');
        return idx >= 0 ? email.substring(idx + 1).toLowerCase(Locale.ROOT) : "";
    }
}
