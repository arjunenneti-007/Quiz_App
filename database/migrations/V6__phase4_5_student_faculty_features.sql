-- ============================================================================
-- V6: Student & Faculty Enhancements (Phases 4 & 5)
-- ============================================================================

ALTER TABLE users
    ADD COLUMN accent_color VARCHAR(32) NOT NULL DEFAULT 'indigo',
    ADD COLUMN department   VARCHAR(120) NULL;

ALTER TABLE quizzes
    ADD COLUMN subject                  VARCHAR(120) NULL,
    ADD COLUMN passing_marks            INT          NOT NULL DEFAULT 0,
    ADD COLUMN negative_marking         BOOLEAN      NOT NULL DEFAULT FALSE,
    ADD COLUMN negative_mark_per_wrong  DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN results_released         BOOLEAN      NOT NULL DEFAULT FALSE,
    ADD COLUMN audience_domain          VARCHAR(150) NULL;

ALTER TABLE attempt_answers
    ADD COLUMN marked_for_review BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE results
    MODIFY COLUMN obtained_marks DECIMAL(7,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN passed BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE question_bank_items (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    faculty_id      BIGINT       NOT NULL,
    subject         VARCHAR(120) NULL,
    question_text   TEXT         NOT NULL,
    question_type   ENUM('MCQ', 'MULTI_SELECT', 'TRUE_FALSE') NOT NULL DEFAULT 'MCQ',
    marks           INT          NOT NULL DEFAULT 1,
    explanation     TEXT         NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_qb_faculty
        FOREIGN KEY (faculty_id) REFERENCES users (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_qb_faculty_subject ON question_bank_items (faculty_id, subject);

CREATE TABLE question_bank_options (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    bank_item_id    BIGINT       NOT NULL,
    option_text     VARCHAR(500) NOT NULL,
    is_correct      BOOLEAN      NOT NULL DEFAULT FALSE,
    display_order   INT          NOT NULL DEFAULT 0,
    CONSTRAINT fk_qbo_item
        FOREIGN KEY (bank_item_id) REFERENCES question_bank_items (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
