-- ============================================================================
-- V7: Super Admin System Settings and Audit Log IP Address (Phase 6)
-- ============================================================================

ALTER TABLE audit_logs
    ADD COLUMN ip_address VARCHAR(45) NULL;

CREATE TABLE system_settings (
    setting_key     VARCHAR(100) PRIMARY KEY,
    setting_value   VARCHAR(500) NOT NULL,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO system_settings (setting_key, setting_value) VALUES
    ('platform_name', 'QuizPro'),
    ('default_result_release_policy', 'IMMEDIATE'),
    ('default_quiz_duration_minutes', '30'),
    ('session_timeout_minutes', '15'),
    ('maintenance_mode', 'false');
