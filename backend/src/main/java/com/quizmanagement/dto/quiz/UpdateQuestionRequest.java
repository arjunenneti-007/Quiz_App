package com.quizmanagement.dto.quiz;

import com.quizmanagement.enums.DifficultyLevel;
import com.quizmanagement.enums.QuestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.List;

public record UpdateQuestionRequest(
        @NotBlank(message = "Question text is required")
        String questionText,

        QuestionType questionType,

        @Min(value = 1, message = "Marks must be at least 1")
        int marks,

        String explanation,
        int displayOrder,

        @Valid
        List<CreateQuestionRequest.OptionInput> options,

        DifficultyLevel difficulty,
        BigDecimal negativeMarks,
        Boolean requiredQuestion,
        String imageUrl,
        String imageAlt,
        Boolean partialMarking,
        Boolean autoEvaluate,
        Boolean caseSensitive,
        Integer maxWords,
        BigDecimal numericalAnswer,
        BigDecimal numericalTolerance,
        String numericalUnit,
        String questionConfigJson
) {
}
