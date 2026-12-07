package com.quizmanagement.dto.attempt;

import com.quizmanagement.dto.quiz.QuestionDto;
import com.quizmanagement.enums.AttemptStatus;

import java.time.LocalDateTime;
import java.util.List;

public record AttemptDto(
        Long id,
        Long quizId,
        String quizTitle,
        Long studentId,
        String studentName,
        String studentEmail,
        int attemptNumber,
        LocalDateTime startedAt,
        LocalDateTime expiresAt,
        LocalDateTime submittedAt,
        AttemptStatus status,
        int timeTakenSeconds,
        long remainingSeconds,
        List<QuestionDto> questions,
        List<SavedAnswerDto> savedAnswers
) {
}
