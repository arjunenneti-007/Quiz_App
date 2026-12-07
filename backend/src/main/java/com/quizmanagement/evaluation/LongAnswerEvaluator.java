package com.quizmanagement.evaluation;

import com.quizmanagement.entity.AttemptAnswer;
import com.quizmanagement.entity.Question;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.enums.QuestionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class LongAnswerEvaluator implements QuestionEvaluator {

    @Override
    public boolean supports(QuestionType type) {
        return type == QuestionType.LONG_ANSWER;
    }

    @Override
    public EvaluationOutcome evaluate(Question question, AttemptAnswer answer, Quiz quiz) {
        boolean answered = answer != null && answer.getTextAnswer() != null && !answer.getTextAnswer().isBlank();
        return new EvaluationOutcome(answered, false, true, BigDecimal.ZERO);
    }
}
