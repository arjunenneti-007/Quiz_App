package com.quizmanagement.entity;

import com.quizmanagement.enums.DifficultyLevel;
import com.quizmanagement.enums.QuestionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false, length = 32)
    @Builder.Default
    private QuestionType questionType = QuestionType.MCQ;

    @Column(name = "marks", nullable = false)
    @Builder.Default
    private int marks = 1;

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private int displayOrder = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false, length = 16)
    @Builder.Default
    private DifficultyLevel difficulty = DifficultyLevel.MEDIUM;

    @Column(name = "negative_marks", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal negativeMarks = BigDecimal.ZERO;

    @Column(name = "required_question", nullable = false)
    @Builder.Default
    private boolean requiredQuestion = true;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "image_alt", length = 255)
    private String imageAlt;

    @Column(name = "partial_marking", nullable = false)
    @Builder.Default
    private boolean partialMarking = false;

    @Column(name = "auto_evaluate", nullable = false)
    @Builder.Default
    private boolean autoEvaluate = true;

    @Column(name = "case_sensitive", nullable = false)
    @Builder.Default
    private boolean caseSensitive = false;

    @Column(name = "max_words")
    private Integer maxWords;

    @Column(name = "numerical_answer", precision = 18, scale = 6)
    private BigDecimal numericalAnswer;

    @Column(name = "numerical_tolerance", precision = 18, scale = 6)
    private BigDecimal numericalTolerance;

    @Column(name = "numerical_unit", length = 50)
    private String numericalUnit;

    @Column(name = "question_config_json", columnDefinition = "TEXT")
    private String questionConfigJson;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    @Builder.Default
    private List<QuestionOption> options = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
