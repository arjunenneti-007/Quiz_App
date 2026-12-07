package com.quizmanagement.evaluation;

import com.quizmanagement.entity.AttemptAnswer;
import com.quizmanagement.entity.Question;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.enums.QuestionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class NumericalEvaluator implements QuestionEvaluator {

    @Override
    public boolean supports(QuestionType type) {
        return type == QuestionType.NUMERICAL_ANSWER;
    }

    @Override
    public EvaluationOutcome evaluate(Question question, AttemptAnswer answer, Quiz quiz) {
        if (answer == null || answer.getTextAnswer() == null || answer.getTextAnswer().isBlank()) {
            return new EvaluationOutcome(false, false, false, BigDecimal.ZERO);
        }
        if (question.getNumericalAnswer() == null) {
            return new EvaluationOutcome(true, false, false, BigDecimal.ZERO);
        }
        try {
            BigDecimal actual = new BigDecimal(answer.getTextAnswer().trim());
            BigDecimal diff = actual.subtract(question.getNumericalAnswer()).abs();
            BigDecimal tolerance = question.getNumericalTolerance() != null
                    ? question.getNumericalTolerance()
                    : BigDecimal.ZERO;
            if (diff.compareTo(tolerance) <= 0) {
                return new EvaluationOutcome(true, true, false, BigDecimal.valueOf(question.getMarks()));
            }
            BigDecimal penalty = SingleChoiceEvaluator.resolvePenalty(question, quiz);
            return new EvaluationOutcome(true, false, false, penalty.negate());
        } catch (NumberFormatException e) {
            return new EvaluationOutcome(true, false, false, BigDecimal.ZERO);
        }
    }
}
