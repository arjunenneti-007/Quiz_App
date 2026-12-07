-- ============================================================================
-- V8: Advanced Question Types, Mixed Evaluation & Manual Grading (Phase 8)
-- ============================================================================

ALTER TABLE questions
    MODIFY COLUMN question_type VARCHAR(32) NOT NULL DEFAULT 'SINGLE_CHOICE',
    ADD COLUMN difficulty VARCHAR(16) NOT NULL DEFAULT 'MEDIUM',
    ADD COLUMN negative_marks DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN required_question BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN image_url VARCHAR(500) NULL,
    ADD COLUMN image_alt VARCHAR(255) NULL,
    ADD COLUMN partial_marking BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN auto_evaluate BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN case_sensitive BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN max_words INT NULL,
    ADD COLUMN numerical_answer DECIMAL(18,6) NULL,
    ADD COLUMN numerical_tolerance DECIMAL(18,6) NULL,
    ADD COLUMN numerical_unit VARCHAR(50) NULL,
    ADD COLUMN question_config_json TEXT NULL;

ALTER TABLE attempt_answers
    ADD COLUMN selected_option_ids_json TEXT NULL,
    ADD COLUMN text_answer TEXT NULL,
    ADD COLUMN structured_answer_json TEXT NULL,
    ADD COLUMN auto_marks_awarded DECIMAL(7,2) NULL,
    ADD COLUMN manual_marks_awarded DECIMAL(7,2) NULL,
    ADD COLUMN needs_manual_grading BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN graded_by_user_id BIGINT NULL,
    ADD COLUMN faculty_feedback TEXT NULL,
    ADD COLUMN graded_at DATETIME NULL,
    ADD CONSTRAINT fk_attempt_answers_grader
        FOREIGN KEY (graded_by_user_id) REFERENCES users (id)
        ON DELETE SET NULL;

ALTER TABLE results
    ADD COLUMN auto_marks DECIMAL(7,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN manual_marks DECIMAL(7,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN pending_manual_grading BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN evaluation_status VARCHAR(24) NOT NULL DEFAULT 'FINAL';

CREATE TABLE grading_audit_logs (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_answer_id   BIGINT       NOT NULL,
    grader_user_id      BIGINT       NOT NULL,
    previous_marks      DECIMAL(7,2) NULL,
    new_marks           DECIMAL(7,2) NOT NULL,
    feedback            TEXT         NULL,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_gal_answer FOREIGN KEY (attempt_answer_id) REFERENCES attempt_answers (id) ON DELETE CASCADE,
    CONSTRAINT fk_gal_grader FOREIGN KEY (grader_user_id) REFERENCES users (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
