package com.quizmanagement.evaluation;

import com.quizmanagement.entity.*;
import com.quizmanagement.enums.EvaluationStatus;
import com.quizmanagement.repository.AttemptAnswerRepository;
import com.quizmanagement.repository.QuestionRepository;
import com.quizmanagement.repository.ResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EvaluationEngineService {

    private final List<QuestionEvaluator> evaluators;
    private final QuestionRepository questionRepository;
    private final AttemptAnswerRepository answerRepository;
    private final ResultRepository resultRepository;

    @Transactional
    public Result evaluateAttempt(QuizAttempt attempt) {
        Quiz quiz = attempt.getQuiz();
        List<Question> questions = questionRepository.findByQuizIdOrderByDisplayOrderAsc(quiz.getId());
        List<AttemptAnswer> answers = answerRepository.findByAttemptId(attempt.getId());
        Map<Long, AttemptAnswer> answerByQ = answers.stream()
                .collect(Collectors.toMap(a -> a.getQuestion().getId(), Function.identity()));

        BigDecimal autoMarks = BigDecimal.ZERO;
        BigDecimal manualMarks = BigDecimal.ZERO;
        int totalMarks = 0;
        int correctCount = 0;
        int incorrectCount = 0;
        int unansweredCount = 0;
        boolean anyPendingManual = false;

        for (Question q : questions) {
            totalMarks += q.getMarks();
            AttemptAnswer ans = answerByQ.get(q.getId());
            QuestionEvaluator evaluator = evaluators.stream()
                    .filter(ev -> ev.supports(q.getQuestionType()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No evaluator for type " + q.getQuestionType()));

            EvaluationOutcome outcome = evaluator.evaluate(q, ans, quiz);

            if (ans != null) {
                ans.setAutoMarksAwarded(outcome.marksAwarded());
                if (outcome.needsManualGrading() && ans.getManualMarksAwarded() == null) {
                    ans.setNeedsManualGrading(true);
                    anyPendingManual = true;
                } else if (ans.getManualMarksAwarded() != null) {
                    ans.setNeedsManualGrading(false);
                    manualMarks = manualMarks.add(ans.getManualMarksAwarded());
                }
                answerRepository.save(ans);
            } else if (outcome.needsManualGrading()) {
                // Unanswered long-answer doesn't block or gets 0 unless faculty reviews
            }

            if (!outcome.answered()) {
                unansweredCount++;
            } else if (outcome.needsManualGrading()) {
                // Pending manual evaluation
            } else if (outcome.correct()) {
                correctCount++;
            } else {
                incorrectCount++;
            }

            autoMarks = autoMarks.add(outcome.marksAwarded());
        }

        if (autoMarks.compareTo(BigDecimal.ZERO) < 0) {
            autoMarks = BigDecimal.ZERO;
        }
        BigDecimal obtainedMarks = autoMarks.add(manualMarks).setScale(2, RoundingMode.HALF_UP);
        if (obtainedMarks.compareTo(BigDecimal.valueOf(totalMarks)) > 0) {
            obtainedMarks = BigDecimal.valueOf(totalMarks).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal percentage = totalMarks > 0
                ? obtainedMarks.multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(totalMarks), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        boolean passed = !anyPendingManual && obtainedMarks.compareTo(BigDecimal.valueOf(quiz.getPassingMarks())) >= 0;

        Result result = resultRepository.findByAttemptId(attempt.getId())
                .orElse(Result.builder().attempt(attempt).build());
        result.setAutoMarks(autoMarks.setScale(2, RoundingMode.HALF_UP));
        result.setManualMarks(manualMarks.setScale(2, RoundingMode.HALF_UP));
        result.setObtainedMarks(obtainedMarks);
        result.setTotalMarks(totalMarks);
        result.setPercentage(percentage);
        result.setPassed(passed);
        result.setCorrectCount(correctCount);
        result.setIncorrectCount(incorrectCount);
        result.setUnansweredCount(unansweredCount);
        result.setPendingManualGrading(anyPendingManual);
        result.setEvaluationStatus(anyPendingManual ? EvaluationStatus.PENDING_MANUAL : EvaluationStatus.FINAL);
        result.setCalculatedAt(LocalDateTime.now());

        return resultRepository.save(result);
    }
}
