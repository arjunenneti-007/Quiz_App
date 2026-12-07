-- ============================================================================
-- V4: Quiz Attempts, Attempt Answers, and Results Tables
-- Note: ON DELETE RESTRICT protects historical student attempts and results.
-- ============================================================================

CREATE TABLE quiz_attempts (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    quiz_id             BIGINT   NOT NULL,
    student_id          BIGINT   NOT NULL,
    attempt_number      INT      NOT NULL DEFAULT 1,
    started_at          DATETIME NOT NULL,
    submitted_at        DATETIME NULL,
    expires_at          DATETIME NOT NULL,
    status              ENUM('IN_PROGRESS', 'SUBMITTED', 'AUTO_SUBMITTED') NOT NULL DEFAULT 'IN_PROGRESS',
    time_taken_seconds  INT      NOT NULL DEFAULT 0,
    CONSTRAINT uq_quiz_student_attempt UNIQUE (quiz_id, student_id, attempt_number),
    CONSTRAINT fk_quiz_attempts_quiz
        FOREIGN KEY (quiz_id) REFERENCES quizzes (id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_quiz_attempts_student
        FOREIGN KEY (student_id) REFERENCES users (id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_quiz_attempts_student ON quiz_attempts (student_id, quiz_id);
CREATE INDEX idx_quiz_attempts_quiz_status ON quiz_attempts (quiz_id, status);

CREATE TABLE attempt_answers (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id          BIGINT   NOT NULL,
    question_id         BIGINT   NOT NULL,
    selected_option_id  BIGINT   NULL,
    answered_at         DATETIME NULL,
    CONSTRAINT uq_attempt_answers_attempt_question UNIQUE (attempt_id, question_id),
    CONSTRAINT fk_attempt_answers_attempt
        FOREIGN KEY (attempt_id) REFERENCES quiz_attempts (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_attempt_answers_question
        FOREIGN KEY (question_id) REFERENCES questions (id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_attempt_answers_option
        FOREIGN KEY (selected_option_id) REFERENCES question_options (id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE results (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id          BIGINT       NOT NULL,
    obtained_marks      INT          NOT NULL DEFAULT 0,
    total_marks         INT          NOT NULL DEFAULT 0,
    percentage          DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    correct_count       INT          NOT NULL DEFAULT 0,
    incorrect_count     INT          NOT NULL DEFAULT 0,
    unanswered_count    INT          NOT NULL DEFAULT 0,
    calculated_at       DATETIME     NOT NULL,
    CONSTRAINT uq_results_attempt UNIQUE (attempt_id),
    CONSTRAINT fk_results_attempt
        FOREIGN KEY (attempt_id) REFERENCES quiz_attempts (id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
