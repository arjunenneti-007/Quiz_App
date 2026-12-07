# QuizPro — System Architecture Overview

## 1. High-Level Architecture
QuizPro follows a layered, stateless client-server architecture:
- **Frontend (`frontend/`)**: React 18 + Vite + TypeScript + Tailwind CSS SPA with role-aware routing (`/student/*`, `/faculty/*`, `/admin/*`), in-memory JWT access token storage, and silent session restoration via `HttpOnly` refresh cookies.
- **Backend (`backend/`)**: Java 21 + Spring Boot 3.4.3 REST API (`/api/v1/*`) organized into `config`, `controller`, `dto`, `entity`, `enums`, `exception`, `mapper`, `repository`, `security`, `service`, `util`, and `validation`.
- **Database (`database/migrations/`)**: MySQL 8.0 relational database managed by Flyway (`V1`–`V5`), with HikariCP connection pooling and strict foreign-key integrity.
- **Email Service**: Brevo SMTP (`JavaMailSender`) abstraction for OTP verification, faculty invitations, and password reset links.

## 2. Security Architecture (Phase 3)
- **Password Hashing**: BCrypt (`strength = 12`).
- **Access Tokens**: Short-lived HS256 JWT (`15 minutes` default) sent in `Authorization: Bearer` header and stored only in React memory.
- **Refresh Tokens**: Cryptographically random opaque tokens hashed with SHA-256 in `refresh_tokens`, delivered via `HttpOnly`, `SameSite` cookies scoped to `/api/v1/auth`, with rotation and reuse detection.
- **RBAC**: `STUDENT`, `FACULTY`, and `SUPER_ADMIN` enforced via Spring Security URL rules, `@PreAuthorize`, and service-layer resource ownership checks.
