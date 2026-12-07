package com.quizmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "attempt_answers",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_attempt_answers_attempt_question",
                columnNames = {"attempt_id", "question_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttemptAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private QuizAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_option_id")
    private QuestionOption selectedOption;

    @Column(name = "answered_at")
    private LocalDateTime answeredAt;

    @Column(name = "marked_for_review", nullable = false)
    @Builder.Default
    private boolean markedForReview = false;

    @Column(name = "selected_option_ids_json", columnDefinition = "TEXT")
    private String selectedOptionIdsJson;

    @Column(name = "text_answer", columnDefinition = "TEXT")
    private String textAnswer;

    @Column(name = "structured_answer_json", columnDefinition = "TEXT")
    private String structuredAnswerJson;

    @Column(name = "auto_marks_awarded", precision = 7, scale = 2)
    private BigDecimal autoMarksAwarded;

    @Column(name = "manual_marks_awarded", precision = 7, scale = 2)
    private BigDecimal manualMarksAwarded;

    @Column(name = "needs_manual_grading", nullable = false)
    @Builder.Default
    private boolean needsManualGrading = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "graded_by_user_id")
    private User gradedByUser;

    @Column(name = "faculty_feedback", columnDefinition = "TEXT")
    private String facultyFeedback;

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;
}
