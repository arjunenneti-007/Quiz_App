package com.quizmanagement.dto.quiz;

import com.quizmanagement.enums.DifficultyLevel;
import com.quizmanagement.enums.QuestionType;

import java.math.BigDecimal;
import java.util.List;

public record QuestionDto(
        Long id,
        String questionText,
        QuestionType questionType,
        int marks,
        String explanation,
        int displayOrder,
        DifficultyLevel difficulty,
        BigDecimal negativeMarks,
        boolean requiredQuestion,
        String imageUrl,
        String imageAlt,
        boolean partialMarking,
        boolean autoEvaluate,
        boolean caseSensitive,
        Integer maxWords,
        BigDecimal numericalAnswer,
        BigDecimal numericalTolerance,
        String numericalUnit,
        String questionConfigJson,
        List<QuestionOptionDto> options
) {
}
