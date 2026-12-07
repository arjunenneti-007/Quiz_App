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
import java.util.List;

@Component
@RequiredArgsConstructor
public class FillInBlankEvaluator implements QuestionEvaluator {

    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(QuestionType type) {
        return type == QuestionType.FILL_IN_THE_BLANK;
    }

    @Override
    public EvaluationOutcome evaluate(Question question, AttemptAnswer answer, Quiz quiz) {
        if (answer == null || answer.getStructuredAnswerJson() == null || answer.getStructuredAnswerJson().isBlank()) {
            return new EvaluationOutcome(false, false, false, BigDecimal.ZERO);
        }
        try {
            List<String> studentBlanks = objectMapper.readValue(answer.getStructuredAnswerJson(), new TypeReference<>() {});
            JsonNode blanksNode = objectMapper.readTree(question.getQuestionConfigJson()).path("blanks");
            if (!blanksNode.isArray() || blanksNode.isEmpty()) {
                return new EvaluationOutcome(true, false, false, BigDecimal.ZERO);
            }

            int totalBlanks = blanksNode.size();
            int correctBlanks = 0;
            for (int i = 0; i < totalBlanks; i++) {
                String actual = i < studentBlanks.size() && studentBlanks.get(i) != null
                        ? ShortAnswerEvaluator.normalize(studentBlanks.get(i), question.isCaseSensitive())
                        : "";
                JsonNode acceptedList = blanksNode.get(i);
                boolean matched = false;
                if (acceptedList.isArray()) {
                    for (JsonNode cand : acceptedList) {
                        if (ShortAnswerEvaluator.normalize(cand.asText(), question.isCaseSensitive()).equals(actual)) {
                            matched = true;
                            break;
                        }
                    }
                } else if (ShortAnswerEvaluator.normalize(acceptedList.asText(), question.isCaseSensitive()).equals(actual)) {
                    matched = true;
                }
                if (matched) correctBlanks++;
            }

            BigDecimal marks = BigDecimal.valueOf(question.getMarks())
                    .multiply(BigDecimal.valueOf(correctBlanks))
                    .divide(BigDecimal.valueOf(totalBlanks), 2, RoundingMode.HALF_UP);
            return new EvaluationOutcome(true, correctBlanks == totalBlanks, false, marks);
        } catch (Exception e) {
            return new EvaluationOutcome(false, false, false, BigDecimal.ZERO);
        }
    }
}
