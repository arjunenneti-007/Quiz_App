-- ============================================================================
-- V3: Quiz Management Tables (Quizzes, Questions, Question Options)
-- ============================================================================

CREATE TABLE quizzes (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    title                   VARCHAR(200) NOT NULL,
    description             TEXT         NULL,
    instructions            TEXT         NULL,
    faculty_id              BIGINT       NOT NULL,
    duration_minutes        INT          NOT NULL DEFAULT 30,
    total_marks             INT          NOT NULL DEFAULT 0,
    start_at                DATETIME     NULL,
    end_at                  DATETIME     NULL,
    max_attempts            INT          NOT NULL DEFAULT 1,
    shuffle_questions       BOOLEAN      NOT NULL DEFAULT FALSE,
    shuffle_options         BOOLEAN      NOT NULL DEFAULT FALSE,
    result_release_policy   ENUM('IMMEDIATE', 'AFTER_CLOSE', 'MANUAL') NOT NULL DEFAULT 'IMMEDIATE',
    status                  ENUM('DRAFT', 'PUBLISHED', 'CLOSED', 'ARCHIVED') NOT NULL DEFAULT 'DRAFT',
    created_at              TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_quizzes_faculty
        FOREIGN KEY (faculty_id) REFERENCES users (id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_quizzes_faculty ON quizzes (faculty_id);
CREATE INDEX idx_quizzes_status_window ON quizzes (status, start_at, end_at);

CREATE TABLE questions (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    quiz_id         BIGINT       NOT NULL,
    question_text   TEXT         NOT NULL,
    question_type   ENUM('MCQ', 'MULTI_SELECT', 'TRUE_FALSE') NOT NULL DEFAULT 'MCQ',
    marks           INT          NOT NULL DEFAULT 1,
    explanation     TEXT         NULL,
    display_order   INT          NOT NULL DEFAULT 0,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_questions_quiz
        FOREIGN KEY (quiz_id) REFERENCES quizzes (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_questions_quiz_order ON questions (quiz_id, display_order);

CREATE TABLE question_options (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id     BIGINT       NOT NULL,
    option_text     VARCHAR(500) NOT NULL,
    is_correct      BOOLEAN      NOT NULL DEFAULT FALSE,
    display_order   INT          NOT NULL DEFAULT 0,
    CONSTRAINT fk_question_options_question
        FOREIGN KEY (question_id) REFERENCES questions (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_question_options_question ON question_options (question_id, display_order);
