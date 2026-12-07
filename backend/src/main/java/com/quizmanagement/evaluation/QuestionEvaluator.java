package com.quizmanagement.evaluation;

import com.quizmanagement.entity.AttemptAnswer;
import com.quizmanagement.entity.Question;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.enums.QuestionType;

public interface QuestionEvaluator {
    boolean supports(QuestionType type);

    EvaluationOutcome evaluate(Question question, AttemptAnswer answer, Quiz quiz);
}
