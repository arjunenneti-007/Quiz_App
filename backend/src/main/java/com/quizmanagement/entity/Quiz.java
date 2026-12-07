package com.quizmanagement.entity;

import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.enums.ResultReleasePolicy;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "quizzes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "instructions", columnDefinition = "TEXT")
    private String instructions;

    @Column(name = "subject", length = 120)
    private String subject;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "faculty_id", nullable = false)
    private User faculty;

    @Column(name = "duration_minutes", nullable = false)
    @Builder.Default
    private int durationMinutes = 30;

    @Column(name = "total_marks", nullable = false)
    @Builder.Default
    private int totalMarks = 0;

    @Column(name = "passing_marks", nullable = false)
    @Builder.Default
    private int passingMarks = 0;

    @Column(name = "negative_marking", nullable = false)
    @Builder.Default
    private boolean negativeMarking = false;

    @Column(name = "negative_mark_per_wrong", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private java.math.BigDecimal negativeMarkPerWrong = java.math.BigDecimal.ZERO;

    @Column(name = "results_released", nullable = false)
    @Builder.Default
    private boolean resultsReleased = false;

    @Column(name = "audience_domain", length = 150)
    private String audienceDomain;

    @Column(name = "leaderboard_enabled", nullable = false)
    @Builder.Default
    private boolean leaderboardEnabled = false;

    @Column(name = "leaderboard_anonymous", nullable = false)
    @Builder.Default
    private boolean leaderboardAnonymous = false;

    @Column(name = "certificate_enabled", nullable = false)
    @Builder.Default
    private boolean certificateEnabled = false;

    @Column(name = "certificate_min_percentage", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private java.math.BigDecimal certificateMinPercentage = new java.math.BigDecimal("60.00");

    @Column(name = "start_at")
    private LocalDateTime startAt;

    @Column(name = "end_at")
    private LocalDateTime endAt;

    @Column(name = "max_attempts", nullable = false)
    @Builder.Default
    private int maxAttempts = 1;

    @Column(name = "shuffle_questions", nullable = false)
    @Builder.Default
    private boolean shuffleQuestions = false;

    @Column(name = "shuffle_options", nullable = false)
    @Builder.Default
    private boolean shuffleOptions = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "result_release_policy", nullable = false, length = 32)
    @Builder.Default
    private ResultReleasePolicy resultReleasePolicy = ResultReleasePolicy.IMMEDIATE;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    @Builder.Default
    private QuizStatus status = QuizStatus.DRAFT;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    @Builder.Default
    private List<Question> questions = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
