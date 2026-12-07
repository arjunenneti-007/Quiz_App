# Database Schema & Migration Plan

All migrations live in `database/migrations/` and are bundled into `classpath:db/migration` by `backend/pom.xml`.

## Migration Files
1. `V1__create_roles_and_users.sql`: `roles`, `users`, `user_roles` (seeds `STUDENT`, `FACULTY`, `SUPER_ADMIN`).
2. `V2__create_email_domains.sql`: `college_email_domains`, `email_verification_tokens`.
3. `V3__create_quiz_tables.sql`: `quizzes`, `questions`, `question_options`.
4. `V4__create_attempt_tables.sql`: `quiz_attempts`, `attempt_answers`, `results` (`ON DELETE RESTRICT` preserves historical attempts and results).
5. `V5__create_audit_and_session_tables.sql`: `audit_logs`, `refresh_tokens`.

## Environment Configuration
- `DB_URL=jdbc:mysql://localhost:3306/quiz_management_system`
- `DB_USERNAME=quiz_app`
- `DB_PASSWORD=<configured via environment>`
