package com.quizmanagement.dto.quiz;

import com.quizmanagement.enums.QuestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateQuestionBankItemRequest(
        @Size(max = 120)
        String subject,

        @NotBlank(message = "Question text is required")
        String questionText,

        QuestionType questionType,

        @Min(value = 1, message = "Marks must be at least 1")
        int marks,

        String explanation,

        @NotEmpty(message = "Options are required")
        @Size(min = 2, message = "At least 2 options are required")
        @Valid
        List<CreateQuestionRequest.OptionInput> options
) {
}
