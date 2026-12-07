package com.quizmanagement.mapper;

import com.quizmanagement.dto.admin.AuditLogDto;
import com.quizmanagement.dto.admin.CollegeEmailDomainResponse;
import com.quizmanagement.dto.attempt.AttemptDto;
import com.quizmanagement.dto.attempt.AttemptSummaryDto;
import com.quizmanagement.dto.attempt.ResultDto;
import com.quizmanagement.dto.attempt.SavedAnswerDto;
import com.quizmanagement.dto.auth.UserSummaryDto;
import com.quizmanagement.dto.phase9.AchievementDto;
import com.quizmanagement.dto.phase9.CertificateDto;
import com.quizmanagement.dto.phase9.CertificateTemplateDto;
import com.quizmanagement.dto.quiz.*;
import com.quizmanagement.dto.user.UserProfileDto;
import com.quizmanagement.entity.*;
import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.enums.ResultReleasePolicy;
import com.quizmanagement.enums.RoleName;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class EntityMapper {

    public UserSummaryDto toUserSummary(User user) {
        Set<RoleName> roleNames = user.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toSet());
        return new UserSummaryDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getAccountStatus(),
                user.isEmailVerified(),
                user.getThemePreference(),
                user.getAccentColor(),
                user.getDepartment(),
                roleNames
        );
    }

    public UserProfileDto toUserProfile(User user) {
        Set<RoleName> roleNames = user.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toSet());
        return new UserProfileDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getAccountStatus(),
                user.isEmailVerified(),
                user.getThemePreference(),
                user.getAccentColor(),
                user.getDepartment(),
                roleNames,
                user.getLastLoginAt(),
                user.getCreatedAt()
        );
    }

    public CollegeEmailDomainResponse toDomainResponse(CollegeEmailDomain entity) {
        return new CollegeEmailDomainResponse(
                entity.getId(),
                entity.getDomain(),
                entity.getCollegeName(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public AuditLogDto toAuditLogDto(AuditLog log) {
        return new AuditLogDto(
                log.getId(),
                log.getActorUser() != null ? log.getActorUser().getId() : null,
                log.getActorUser() != null ? log.getActorUser().getEmail() : "SYSTEM",
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getDetails(),
                log.getIpAddress(),
                log.getCreatedAt()
        );
    }

    public String computeAvailabilityStatus(Quiz quiz) {
        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            return quiz.getStatus().name();
        }
        LocalDateTime now = LocalDateTime.now();
        if (quiz.getStartAt() != null && now.isBefore(quiz.getStartAt())) {
            return "UPCOMING";
        }
        if (quiz.getEndAt() != null && now.isAfter(quiz.getEndAt())) {
            return "ENDED";
        }
        return "ACTIVE";
    }

    public boolean isResultVisibleToStudent(Quiz quiz) {
        if (quiz.isResultsReleased()) {
            return true;
        }
        if (quiz.getResultReleasePolicy() == ResultReleasePolicy.IMMEDIATE) {
            return true;
        }
        if (quiz.getResultReleasePolicy() == ResultReleasePolicy.AFTER_CLOSE) {
            return quiz.getStatus() == QuizStatus.CLOSED
                    || (quiz.getEndAt() != null && LocalDateTime.now().isAfter(quiz.getEndAt()));
        }
        return false;
    }

    public QuizSummaryDto toQuizSummary(Quiz quiz, long attemptCount, long myAttemptsUsed) {
        return new QuizSummaryDto(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getSubject(),
                quiz.getFaculty().getId(),
                quiz.getFaculty().getFullName(),
                quiz.getDurationMinutes(),
                quiz.getTotalMarks(),
                quiz.getPassingMarks(),
                quiz.getQuestions() != null ? quiz.getQuestions().size() : 0,
                quiz.getStartAt(),
                quiz.getEndAt(),
                quiz.getMaxAttempts(),
                quiz.isNegativeMarking(),
                quiz.getNegativeMarkPerWrong(),
                quiz.isResultsReleased(),
                quiz.getAudienceDomain(),
                quiz.isLeaderboardEnabled(),
                quiz.isLeaderboardAnonymous(),
                quiz.isCertificateEnabled(),
                quiz.getCertificateMinPercentage(),
                quiz.getStatus(),
                quiz.getResultReleasePolicy(),
                attemptCount,
                myAttemptsUsed,
                computeAvailabilityStatus(quiz),
                quiz.getCreatedAt()
        );
    }

    public QuizDetailDto toQuizDetail(Quiz quiz, boolean includeCorrectAnswers, long myAttemptsUsed) {
        List<QuestionDto> questionDtos = quiz.getQuestions().stream()
                .map(q -> toQuestionDto(q, includeCorrectAnswers))
                .toList();
        String availability = computeAvailabilityStatus(quiz);
        boolean eligible = "ACTIVE".equals(availability) && myAttemptsUsed < quiz.getMaxAttempts();
        return new QuizDetailDto(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getInstructions(),
                quiz.getSubject(),
                quiz.getFaculty().getId(),
                quiz.getFaculty().getFullName(),
                quiz.getDurationMinutes(),
                quiz.getTotalMarks(),
                quiz.getPassingMarks(),
                quiz.getStartAt(),
                quiz.getEndAt(),
                quiz.getMaxAttempts(),
                quiz.isNegativeMarking(),
                quiz.getNegativeMarkPerWrong(),
                quiz.isShuffleQuestions(),
                quiz.isShuffleOptions(),
                quiz.isResultsReleased(),
                quiz.getAudienceDomain(),
                quiz.isLeaderboardEnabled(),
                quiz.isLeaderboardAnonymous(),
                quiz.isCertificateEnabled(),
                quiz.getCertificateMinPercentage(),
                quiz.getResultReleasePolicy(),
                quiz.getStatus(),
                myAttemptsUsed,
                availability,
                eligible,
                questionDtos,
                quiz.getCreatedAt()
        );
    }

    public QuestionDto toQuestionDto(Question question, boolean includeCorrectAnswers) {
        List<QuestionOptionDto> optionDtos = question.getOptions().stream()
                .map(opt -> new QuestionOptionDto(
                        opt.getId(),
                        opt.getOptionText(),
                        opt.getDisplayOrder(),
                        includeCorrectAnswers ? opt.isCorrect() : null
                ))
                .toList();
        return new QuestionDto(
                question.getId(),
                question.getQuestionText(),
                question.getQuestionType(),
                question.getMarks(),
                includeCorrectAnswers ? question.getExplanation() : null,
                question.getDisplayOrder(),
                question.getDifficulty(),
                question.getNegativeMarks(),
                question.isRequiredQuestion(),
                question.getImageUrl(),
                question.getImageAlt(),
                question.isPartialMarking(),
                question.isAutoEvaluate(),
                question.isCaseSensitive(),
                question.getMaxWords(),
                includeCorrectAnswers ? question.getNumericalAnswer() : null,
                includeCorrectAnswers ? question.getNumericalTolerance() : null,
                question.getNumericalUnit(),
                includeCorrectAnswers ? question.getQuestionConfigJson() : sanitizeConfigForStudent(question),
                optionDtos
        );
    }

    private String sanitizeConfigForStudent(Question question) {
        // Expose only non-answer structure (e.g. blankCount for FILL_IN_THE_BLANK, or matchPairs left/right)
        return switch (question.getQuestionType()) {
            case MATCH_THE_FOLLOWING, FILL_IN_THE_BLANK -> question.getQuestionConfigJson();
            default -> null;
        };
    }

    public QuestionBankItemDto toQuestionBankItemDto(QuestionBankItem item) {
        List<QuestionOptionDto> optionDtos = item.getOptions().stream()
                .map(opt -> new QuestionOptionDto(
                        opt.getId(),
                        opt.getOptionText(),
                        opt.getDisplayOrder(),
                        opt.isCorrect()
                ))
                .toList();
        return new QuestionBankItemDto(
                item.getId(),
                item.getSubject(),
                item.getQuestionText(),
                item.getQuestionType(),
                item.getMarks(),
                item.getExplanation(),
                optionDtos,
                item.getCreatedAt()
        );
    }

    public AttemptDto toAttemptDto(QuizAttempt attempt, List<Question> questions, List<AttemptAnswer> answers) {
        List<QuestionDto> safeQuestions = questions.stream()
                .map(q -> toQuestionDto(q, false))
                .toList();
        List<SavedAnswerDto> savedAnswerDtos = answers.stream()
                .map(a -> new SavedAnswerDto(
                        a.getQuestion().getId(),
                        a.getSelectedOption() != null ? a.getSelectedOption().getId() : null,
                        a.isMarkedForReview(),
                        a.getSelectedOptionIdsJson(),
                        a.getTextAnswer(),
                        a.getStructuredAnswerJson(),
                        a.getManualMarksAwarded(),
                        a.getFacultyFeedback(),
                        a.getAnsweredAt()
                ))
                .toList();
        long remainingSeconds = Math.max(0, Duration.between(LocalDateTime.now(), attempt.getExpiresAt()).getSeconds());
        return new AttemptDto(
                attempt.getId(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getStudent().getId(),
                attempt.getStudent().getFullName(),
                attempt.getStudent().getEmail(),
                attempt.getAttemptNumber(),
                attempt.getStartedAt(),
                attempt.getExpiresAt(),
                attempt.getSubmittedAt(),
                attempt.getStatus(),
                attempt.getTimeTakenSeconds(),
                remainingSeconds,
                safeQuestions,
                savedAnswerDtos
        );
    }

    public AttemptSummaryDto toAttemptSummary(QuizAttempt attempt, boolean includeScore) {
        Result res = attempt.getResult();
        boolean released = isResultVisibleToStudent(attempt.getQuiz());
        boolean expose = includeScore || released;
        return new AttemptSummaryDto(
                attempt.getId(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getQuiz().getSubject(),
                attempt.getStudent().getId(),
                attempt.getStudent().getFullName(),
                attempt.getStudent().getEmail(),
                attempt.getAttemptNumber(),
                attempt.getStartedAt(),
                attempt.getSubmittedAt(),
                attempt.getStatus(),
                attempt.getTimeTakenSeconds(),
                released,
                expose && res != null ? res.getObtainedMarks() : null,
                expose && res != null ? res.getTotalMarks() : null,
                expose && res != null ? res.getPercentage() : null,
                expose && res != null ? res.isPassed() : null
        );
    }

    public ResultDto toResultDto(Result result, boolean released) {
        QuizAttempt attempt = result.getAttempt();
        return new ResultDto(
                result.getId(),
                attempt.getId(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getStudent().getId(),
                attempt.getStudent().getFullName(),
                attempt.getStudent().getEmail(),
                result.getObtainedMarks(),
                result.getAutoMarks(),
                result.getManualMarks(),
                result.getTotalMarks(),
                result.getPercentage(),
                result.isPassed(),
                result.getCorrectCount(),
                result.getIncorrectCount(),
                result.getUnansweredCount(),
                attempt.getTimeTakenSeconds(),
                released,
                result.isPendingManualGrading(),
                result.getEvaluationStatus(),
                result.getCalculatedAt()
        );
    }

    public AchievementDto toAchievementDto(Achievement a) {
        return new AchievementDto(a.getId(), a.getCode(), a.getTitle(), a.getDescription(), a.getEarnedAt());
    }

    public CertificateDto toCertificateDto(Certificate c) {
        return new CertificateDto(
                c.getId(),
                c.getCertificateUid(),
                c.getStudent().getId(),
                c.getStudentName(),
                c.getQuiz().getId(),
                c.getQuizTitle(),
                c.getInstitutionName(),
                c.getPercentage(),
                c.getIssuedAt(),
                c.isRevoked(),
                c.getRevocationReason()
        );
    }

    public CertificateTemplateDto toCertificateTemplateDto(CertificateTemplate t) {
        return new CertificateTemplateDto(
                t.getId(),
                t.getName(),
                t.getInstitutionName(),
                t.getSignatureTitle(),
                t.getAccentColor(),
                t.isActive()
        );
    }
}
