# API Module Specification (`/api/v1`)

## Authentication (`/api/v1/auth`)
- `POST /register/student` — Student self-registration with active college domain validation + OTP dispatch.
- `POST /verify-otp` — Verifies 6-digit OTP and activates student account.
- `POST /resend-otp` — Resends OTP with cooldown and invalidates prior OTPs.
- `POST /login` — Authenticates user, enforces role & active/verified status, returns JWT + sets `HttpOnly` refresh cookie.
- `POST /refresh` — Rotates refresh token cookie and issues a new access token.
- `POST /logout` — Revokes refresh token and clears cookie.
- `POST /forgot-password` — Issues single-use reset token (non-enumerating response).
- `POST /reset-password` — Resets password and revokes all active refresh tokens.
- `POST /accept-invite` — Activates invited faculty account and sets initial password.

## User & Role Directory (`/api/v1`)
- `GET /users/me`, `PUT /users/me` — Authenticated user's own profile.
- `GET /students` (`FACULTY`, `SUPER_ADMIN`), `GET /faculty` (`SUPER_ADMIN`).

## Super Admin (`/api/v1/admin` — `SUPER_ADMIN` only)
- `GET /users`, `GET /users/{id}`, `PUT /users/{id}/status`
- `POST /faculty/invite`
- `GET /email-domains`, `POST /email-domains`, `PUT /email-domains/{id}`
- `GET /audit-logs`

## Quiz, Question, Attempt & Result Modules
- `GET/POST /quizzes`, `GET/PUT/DELETE /quizzes/{id}`
- `POST /quizzes/{quizId}/questions`, `PUT/DELETE /questions/{id}`
- `POST /quizzes/{quizId}/attempts`, `GET /attempts/{id}`, `POST /attempts/{id}/submit`
- `GET /results`, `GET /results/{attemptId}`
