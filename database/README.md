# Database Migrations (Flyway + MySQL 8)

All schema changes are versioned in `database/migrations/` using Flyway naming conventions (`V{version}__{description}.sql`).

The Spring Boot backend includes `database/migrations/` as a classpath resource (`db/migration`) via `backend/pom.xml`, ensuring a single source of truth across local development, CI/CD, and production JAR deployments.

## Migration History
- `V1__init_schema.sql`: Core schema for `college_config`, `users`, `email_otps`, `quizzes`, `questions`, `attempts`, `attempt_answers`, `results`, and `audit_logs`.
