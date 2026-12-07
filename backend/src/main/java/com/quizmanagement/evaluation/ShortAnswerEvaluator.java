package com.quizmanagement.evaluation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizmanagement.entity.AttemptAnswer;
import com.quizmanagement.entity.Question;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.enums.QuestionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ShortAnswerEvaluator implements QuestionEvaluator {

    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(QuestionType type) {
        return type == QuestionType.SHORT_ANSWER;
    }

    @Override
    public EvaluationOutcome evaluate(Question question, AttemptAnswer answer, Quiz quiz) {
        if (answer == null || answer.getTextAnswer() == null || answer.getTextAnswer().isBlank()) {
            return new EvaluationOutcome(false, false, !question.isAutoEvaluate(), BigDecimal.ZERO);
        }
        if (!question.isAutoEvaluate()) {
            return new EvaluationOutcome(true, false, true, BigDecimal.ZERO);
        }

        String actual = normalize(answer.getTextAnswer(), question.isCaseSensitive());
        List<String> accepted = parseAcceptedAnswers(question.getQuestionConfigJson());
        boolean matched = accepted.stream()
                .map(a -> normalize(a, question.isCaseSensitive()))
                .anyMatch(a -> a.equals(actual));

        if (matched) {
            return new EvaluationOutcome(true, true, false, BigDecimal.valueOf(question.getMarks()));
        }
        return new EvaluationOutcome(true, false, false, BigDecimal.ZERO);
    }

    public static String normalize(String text, boolean caseSensitive) {
        String collapsed = text.trim().replaceAll("\\s+", " ");
        return caseSensitive ? collapsed : collapsed.toLowerCase();
    }

    private List<String> parseAcceptedAnswers(String configJson) {
        List<String> result = new ArrayList<>();
        if (configJson == null || configJson.isBlank()) {
            return result;
        }
        try {
            JsonNode root = objectMapper.readTree(configJson);
            JsonNode arr = root.path("acceptedAnswers");
            if (arr.isArray()) {
                arr.forEach(n -> {
                    if (!n.asText().isBlank()) result.add(n.asText());
                });
            }
        } catch (Exception ignored) {
        }
        return result;
    }
}
