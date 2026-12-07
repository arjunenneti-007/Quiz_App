# QuizPro — Online Quiz Management System

A full-stack, role-based Online Quiz Management System built for colleges with **React + Vite + TypeScript + Tailwind CSS** on the frontend and **Java 21 + Spring Boot + Spring Security + Spring Data JPA + MySQL** on the backend.

## Project Structure

```text
QUIZ/
├── frontend/          # React + Vite + TypeScript + Tailwind CSS SPA
├── backend/           # Spring Boot 3 REST API (Maven)
├── database/          # Flyway SQL migrations & schema docs
├── docs/              # Architecture, DB plan, API modules, Roadmap, Risks
└── tests/             # Integration, API (.http), and E2E test suites
```

## Quick Start (Phase 1 Foundation)

### 1. Database Setup (MySQL 8+)
```sql
CREATE DATABASE IF NOT EXISTS quizpro_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Backend (`backend/`)
```bash
cd backend
mvn spring-boot:run
```
Health check: `GET http://localhost:8080/api/v1/health`

### 3. Frontend (`frontend/`)
```bash
cd frontend
npm install
npm run dev
```
App URL: `http://localhost:5173`

## Implemented Modules
- **Phases 1–3**: Foundation, MySQL/Flyway schema (`V1`–`V5`), Spring Security + JWT + `HttpOnly` Refresh Token Rotation, College Email OTP Verification, Faculty Invitation Provisioning, Super Admin Bootstrap, and Auth UI.
- **Phase 4 (Student Module)**: Student Dashboard, Available & Upcoming Quizzes (search/subject filter/sort/pagination), Quiz Details & Rules Confirmation, Timed Quiz Attempt Interface (auto-save, mark-for-review, navigator palette, server-authoritative timer & auto-submit), Attempt History, Results (respecting release policies), Performance Analytics, and Profile/Theme Settings.
- **Phase 5 (Faculty Module)**: Faculty Dashboard, Quiz Creation & Editor (negative marking, passing marks, audience domain, randomization, release policies), Question Bank & Reordering, Read-Only Quiz Preview, Controlled Publishing/Archiving/Duplication, Quiz Monitoring, Attempt Inspection, Results Release & CSV Export, and Analytics/Missed-Question Reports.
- **Phase 6 (Super Admin Module)**: Platform Control Center, Student Management & CSV Export, Faculty Invitations & Department Assignment, Dynamic College Email Domain Management, Platform Quiz/Attempt/Result Monitoring, Department & Participation Analytics, Immutable Audit Logs (with IP), Event Notifications, System Settings, and Final Super Admin Protection.
- **Phase 7 (Integration, Security & Deployment)**: Auth Rate Limiting, Security Headers, Full Integration Test Suite, Vercel & Docker/Render Deployment Configs.
- **Phase 8 (Advanced Question Engine)**: 9 Question Types (`SINGLE_CHOICE`, `MULTIPLE_CHOICE`, `TRUE_FALSE`, `SHORT_ANSWER`, `LONG_ANSWER`, `FILL_IN_THE_BLANK`, `MATCH_THE_FOLLOWING`, `NUMERICAL_ANSWER`, `IMAGE_BASED`), Extensible `QuestionEvaluator` Engine, Manual Grading Queue & Audit Logs, Image Uploads.
- **Phase 9 (Analytics, Leaderboards, Certificates & Reports)**: Quiz & Overall Leaderboards, Event-Driven Achievements, QR-Verified Certificates & Revocation, OpenPDF & Apache POI Excel (`.xlsx`) / CSV Reports.
- **Phase 10 (Production Deployment & CI/CD)**: Production `prod` profile with fail-fast secret validation, graceful shutdown, `.github/workflows/` CI pipelines, Vercel caching/rewrites, and [Production Deployment Guide](docs/DEPLOYMENT.md) & [Security Checklist](docs/PRODUCTION_SECURITY_CHECKLIST.md).

## Documentation
- [Architecture Overview](docs/ARCHITECTURE.md)
- [Database Plan](docs/DATABASE_PLAN.md)
- [API Module Plan](docs/API_MODULES.md)
- [Implementation Roadmap](docs/ROADMAP.md)
- [Technical Risks](docs/TECHNICAL_RISKS.md)
