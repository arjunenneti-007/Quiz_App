package com.quizmanagement.dto.quiz;

import com.quizmanagement.enums.QuestionType;

import java.time.Instant;
import java.util.List;

public record QuestionBankItemDto(
        Long id,
        String subject,
        String questionText,
        QuestionType questionType,
        int marks,
        String explanation,
        List<QuestionOptionDto> options,
        Instant createdAt
) {
}
