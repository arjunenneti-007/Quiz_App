package com.quizmanagement.entity;

import com.quizmanagement.enums.EvaluationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false, unique = true)
    private QuizAttempt attempt;

    @Column(name = "obtained_marks", nullable = false, precision = 7, scale = 2)
    @Builder.Default
    private BigDecimal obtainedMarks = BigDecimal.ZERO;

    @Column(name = "total_marks", nullable = false)
    @Builder.Default
    private int totalMarks = 0;

    @Column(name = "percentage", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal percentage = BigDecimal.ZERO;

    @Column(name = "passed", nullable = false)
    @Builder.Default
    private boolean passed = false;

    @Column(name = "correct_count", nullable = false)
    @Builder.Default
    private int correctCount = 0;

    @Column(name = "incorrect_count", nullable = false)
    @Builder.Default
    private int incorrectCount = 0;

    @Column(name = "unanswered_count", nullable = false)
    @Builder.Default
    private int unansweredCount = 0;

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;

    @Column(name = "auto_marks", nullable = false, precision = 7, scale = 2)
    @Builder.Default
    private BigDecimal autoMarks = BigDecimal.ZERO;

    @Column(name = "manual_marks", nullable = false, precision = 7, scale = 2)
    @Builder.Default
    private BigDecimal manualMarks = BigDecimal.ZERO;

    @Column(name = "pending_manual_grading", nullable = false)
    @Builder.Default
    private boolean pendingManualGrading = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "evaluation_status", nullable = false, length = 24)
    @Builder.Default
    private EvaluationStatus evaluationStatus = EvaluationStatus.FINAL;
}
