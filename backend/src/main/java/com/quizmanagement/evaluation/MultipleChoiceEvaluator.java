package com.quizmanagement.evaluation;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizmanagement.entity.AttemptAnswer;
import com.quizmanagement.entity.Question;
import com.quizmanagement.entity.QuestionOption;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.enums.QuestionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MultipleChoiceEvaluator implements QuestionEvaluator {

    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(QuestionType type) {
        return type == QuestionType.MULTIPLE_CHOICE || type == QuestionType.MULTI_SELECT;
    }

    @Override
    public EvaluationOutcome evaluate(Question question, AttemptAnswer answer, Quiz quiz) {
        if (answer == null || answer.getSelectedOptionIdsJson() == null || answer.getSelectedOptionIdsJson().isBlank()) {
            return new EvaluationOutcome(false, false, false, BigDecimal.ZERO);
        }

        Set<Long> selectedIds = parseSelectedIds(answer.getSelectedOptionIdsJson());
        if (selectedIds.isEmpty()) {
            return new EvaluationOutcome(false, false, false, BigDecimal.ZERO);
        }

        Set<Long> correctIds = question.getOptions().stream()
                .filter(QuestionOption::isCorrect)
                .map(QuestionOption::getId)
                .collect(Collectors.toSet());

        if (correctIds.isEmpty()) {
            return new EvaluationOutcome(true, false, false, BigDecimal.ZERO);
        }

        if (selectedIds.equals(correctIds)) {
            return new EvaluationOutcome(true, true, false, BigDecimal.valueOf(question.getMarks()));
        }

        if (!question.isPartialMarking()) {
            BigDecimal penalty = SingleChoiceEvaluator.resolvePenalty(question, quiz);
            return new EvaluationOutcome(true, false, false, penalty.negate());
        }

        long correctSelected = selectedIds.stream().filter(correctIds::contains).count();
        long wrongSelected = selectedIds.stream().filter(id -> !correctIds.contains(id)).count();
        long totalWrongOptions = Math.max(1, question.getOptions().size() - correctIds.size());

        BigDecimal maxMarks = BigDecimal.valueOf(question.getMarks());
        BigDecimal positive = maxMarks
                .multiply(BigDecimal.valueOf(correctSelected))
                .divide(BigDecimal.valueOf(correctIds.size()), 4, RoundingMode.HALF_UP);
        BigDecimal deduction = maxMarks
                .multiply(BigDecimal.valueOf(wrongSelected))
                .divide(BigDecimal.valueOf(totalWrongOptions), 4, RoundingMode.HALF_UP);

        BigDecimal score = positive.subtract(deduction).setScale(2, RoundingMode.HALF_UP);
        if (score.compareTo(BigDecimal.ZERO) < 0) {
            score = BigDecimal.ZERO;
        }
        if (score.compareTo(maxMarks) > 0) {
            score = maxMarks;
        }
        return new EvaluationOutcome(true, false, false, score);
    }

    private Set<Long> parseSelectedIds(String json) {
        try {
            List<Long> ids = objectMapper.readValue(json, new TypeReference<>() {});
            return new HashSet<>(ids);
        } catch (Exception e) {
            return Set.of();
        }
    }
}
