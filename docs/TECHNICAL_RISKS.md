# Technical Risks & Mitigations

1. **Refresh Token Theft / Replay**: Mitigated by storing SHA-256 hashes in `refresh_tokens`, delivering tokens via `HttpOnly` cookies, rotating on every `/refresh`, and revoking all user sessions if a revoked token is reused.
2. **Domain Spoofing / Unauthorized Registration**: Mitigated by validating email domains server-side against `college_email_domains.active = true` and requiring 6-digit OTP verification before activation.
3. **Accidental Historical Data Loss**: Mitigated by `ON DELETE RESTRICT` on `quiz_attempts` and `results`, plus soft-archiving quizzes (`ARCHIVED`) when attempts exist.
4. **Answer Leakage to Students**: Mitigated by `EntityMapper.toQuestionDto(q, false)` omitting `isCorrect` and `explanation` on all student-facing endpoints.
5. **SMTP Credentials Missing in Local Dev**: `SmtpEmailService` logs a clear warning and reports `emailDispatched: false` without pretending emails were sent.
