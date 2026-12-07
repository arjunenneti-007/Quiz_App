# QuizPro Test Suite

- **Backend Integration & Security Tests**: `backend/src/test/java/com/quizmanagement/`
  - `QuizManagementApplicationTests`: App startup, health check, Super Admin bootstrap, JPA entity relationships.
  - `AuthAndSecurityIntegrationTests`: Registration, domain validation, OTP verification/expiry, faculty invitation, JWT/refresh rotation/reuse detection, RBAC, and resource ownership enforcement.
- **Run Backend Tests**: `cd backend && mvn test`
- **Frontend Typecheck & Build**: `cd frontend && npm run build`
