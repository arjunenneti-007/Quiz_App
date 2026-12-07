# Production Security Checklist

- [x] BCrypt password hashing (`strength = 12`)
- [x] Short-lived HS256 JWT access tokens stored in React memory (not `localStorage`)
- [x] `HttpOnly`, `Secure`, `SameSite` refresh token cookies with SHA-256 DB hashing, rotation, and reuse detection
- [x] Startup fail-fast guard (`StartupConfigValidator`) preventing default dev `JWT_SECRET` in `prod`
- [x] Sliding-window rate limiting (`RateLimitingFilter`) on `/api/v1/auth/**`
- [x] Security HTTP headers (`X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`)
- [x] Strict RBAC (`STUDENT`, `FACULTY`, `SUPER_ADMIN`) + resource ownership checks + final Super Admin protection
- [x] Sanitized `/actuator/health` (`show-details: never`) and Swagger/OpenAPI disabled in `prod`
- [x] Image upload content-type & 5 MB size validation (executables blocked)
- [x] `.env` excluded via `.gitignore`; all secrets injected via environment variables
- [ ] Configure live HTTPS domains, Brevo SMTP credentials, and managed MySQL firewall rules during hosting setup
