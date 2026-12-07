package com.quizmanagement.evaluation;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizmanagement.entity.AttemptAnswer;
import com.quizmanagement.entity.Question;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.enums.QuestionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class MatchFollowingEvaluator implements QuestionEvaluator {

    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(QuestionType type) {
        return type == QuestionType.MATCH_THE_FOLLOWING;
    }

    @Override
    public EvaluationOutcome evaluate(Question question, AttemptAnswer answer, Quiz quiz) {
        if (answer == null || answer.getStructuredAnswerJson() == null || answer.getStructuredAnswerJson().isBlank()) {
            return new EvaluationOutcome(false, false, false, BigDecimal.ZERO);
        }
        try {
            Map<String, String> studentMap = objectMapper.readValue(answer.getStructuredAnswerJson(), new TypeReference<>() {});
            JsonNode pairsNode = objectMapper.readTree(question.getQuestionConfigJson()).path("matchPairs");
            if (!pairsNode.isArray() || pairsNode.isEmpty()) {
                return new EvaluationOutcome(true, false, false, BigDecimal.ZERO);
            }

            int total = pairsNode.size();
            int correct = 0;
            for (JsonNode pair : pairsNode) {
                String left = pair.path("left").asText();
                String right = pair.path("right").asText();
                String selected = studentMap.get(left);
                if (selected != null && selected.trim().equals(right.trim())) {
                    correct++;
                }
            }

            BigDecimal marks = BigDecimal.valueOf(question.getMarks())
                    .multiply(BigDecimal.valueOf(correct))
                    .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
            return new EvaluationOutcome(true, correct == total, false, marks);
        } catch (Exception e) {
            return new EvaluationOutcome(false, false, false, BigDecimal.ZERO);
        }
    }
}
