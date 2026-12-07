package com.quizmanagement.dto.attempt;

import jakarta.validation.Valid;

import java.util.List;

public record SubmitAttemptRequest(
        @Valid
        List<SubmitAnswerRequest> answers
) {
}
