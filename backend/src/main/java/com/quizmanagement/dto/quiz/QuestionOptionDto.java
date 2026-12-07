package com.quizmanagement.dto.quiz;

public record QuestionOptionDto(
        Long id,
        String optionText,
        Integer displayOrder,
        Boolean isCorrect
) {
}
