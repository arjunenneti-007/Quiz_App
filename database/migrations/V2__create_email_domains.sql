-- ============================================================================
-- V2: College Email Domains and Verification / Invitation / Reset Tokens
-- ============================================================================

CREATE TABLE college_email_domains (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    domain          VARCHAR(150) NOT NULL,
    college_name    VARCHAR(200) NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_college_email_domains_domain UNIQUE (domain)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_college_email_domains_active ON college_email_domains (active);

CREATE TABLE email_verification_tokens (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT       NOT NULL,
    token_hash      VARCHAR(255) NOT NULL,
    purpose         ENUM('REGISTER_OTP', 'FACULTY_INVITE', 'PASSWORD_RESET') NOT NULL,
    expires_at      DATETIME     NOT NULL,
    verified_at     DATETIME     NULL,
    attempts_count  INT          NOT NULL DEFAULT 0,
    invalidated     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_email_verification_tokens_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_evt_user_purpose ON email_verification_tokens (user_id, purpose);
CREATE INDEX idx_evt_token_hash ON email_verification_tokens (token_hash);
