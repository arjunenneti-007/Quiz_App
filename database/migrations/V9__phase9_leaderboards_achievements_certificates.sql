-- ============================================================================
-- V9: Leaderboards, Student Achievements & Certificates (Phase 9)
-- ============================================================================

ALTER TABLE quizzes
    ADD COLUMN leaderboard_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN leaderboard_anonymous BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN certificate_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN certificate_min_percentage DECIMAL(5,2) NOT NULL DEFAULT 60.00;

CREATE TABLE achievements (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id  BIGINT       NOT NULL,
    code        VARCHAR(64)  NOT NULL,
    title       VARCHAR(150) NOT NULL,
    description VARCHAR(500) NOT NULL,
    earned_at   DATETIME     NOT NULL,
    CONSTRAINT uq_student_achievement UNIQUE (student_id, code),
    CONSTRAINT fk_achievements_student FOREIGN KEY (student_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE certificate_templates (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    name                VARCHAR(120) NOT NULL,
    institution_name    VARCHAR(200) NOT NULL,
    signature_title     VARCHAR(150) NOT NULL,
    accent_color        VARCHAR(32)  NOT NULL DEFAULT '#4f46e5',
    active              BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO certificate_templates (name, institution_name, signature_title, accent_color, active)
VALUES ('Default Academic Certificate', 'QuizPro Institutional Assessment', 'Controller of Examinations', '#4f46e5', TRUE);

CREATE TABLE certificates (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    certificate_uid     VARCHAR(64)  NOT NULL,
    student_id          BIGINT       NOT NULL,
    quiz_id             BIGINT       NOT NULL,
    attempt_id          BIGINT       NOT NULL,
    template_id         BIGINT       NULL,
    student_name        VARCHAR(120) NOT NULL,
    quiz_title          VARCHAR(200) NOT NULL,
    institution_name    VARCHAR(200) NOT NULL,
    percentage          DECIMAL(5,2) NOT NULL,
    issued_at           DATETIME     NOT NULL,
    revoked             BOOLEAN      NOT NULL DEFAULT FALSE,
    revoked_at          DATETIME     NULL,
    revocation_reason   VARCHAR(500) NULL,
    issued_by_user_id   BIGINT       NULL,
    CONSTRAINT uq_certificate_uid UNIQUE (certificate_uid),
    CONSTRAINT uq_certificate_attempt UNIQUE (attempt_id),
    CONSTRAINT fk_cert_student FOREIGN KEY (student_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_cert_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes (id) ON DELETE RESTRICT,
    CONSTRAINT fk_cert_attempt FOREIGN KEY (attempt_id) REFERENCES quiz_attempts (id) ON DELETE RESTRICT,
    CONSTRAINT fk_cert_template FOREIGN KEY (template_id) REFERENCES certificate_templates (id) ON DELETE SET NULL,
    CONSTRAINT fk_cert_issuer FOREIGN KEY (issued_by_user_id) REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
