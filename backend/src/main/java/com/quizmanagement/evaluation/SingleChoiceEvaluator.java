package com.quizmanagement.evaluation;

import com.quizmanagement.entity.AttemptAnswer;
import com.quizmanagement.entity.Question;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.enums.QuestionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SingleChoiceEvaluator implements QuestionEvaluator {

    @Override
    public boolean supports(QuestionType type) {
        return type == QuestionType.MCQ
                || type == QuestionType.SINGLE_CHOICE
                || type == QuestionType.TRUE_FALSE
                || type == QuestionType.IMAGE_BASED;
    }

    @Override
    public EvaluationOutcome evaluate(Question question, AttemptAnswer answer, Quiz quiz) {
        if (answer == null || answer.getSelectedOption() == null) {
            return new EvaluationOutcome(false, false, false, BigDecimal.ZERO);
        }
        if (answer.getSelectedOption().isCorrect()) {
            return new EvaluationOutcome(true, true, false, BigDecimal.valueOf(question.getMarks()));
        }
        BigDecimal penalty = resolvePenalty(question, quiz);
        return new EvaluationOutcome(true, false, false, penalty.negate());
    }

    public static BigDecimal resolvePenalty(Question question, Quiz quiz) {
        if (question.getNegativeMarks() != null && question.getNegativeMarks().compareTo(BigDecimal.ZERO) > 0) {
            return question.getNegativeMarks();
        }
        if (quiz.isNegativeMarking() && quiz.getNegativeMarkPerWrong() != null) {
            return quiz.getNegativeMarkPerWrong();
        }
        return BigDecimal.ZERO;
    }
}
