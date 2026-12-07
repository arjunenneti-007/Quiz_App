package com.quizmanagement.evaluation;

import java.math.BigDecimal;

public record EvaluationOutcome(
        boolean answered,
        boolean correct,
        boolean needsManualGrading,
        BigDecimal marksAwarded
) {
}
