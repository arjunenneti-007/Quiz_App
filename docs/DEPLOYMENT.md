# QuizPro — Production Deployment, Infrastructure & Recovery Guide

## 1. Production Architecture
- **Frontend**: React 18 + Vite + TypeScript + Tailwind CSS hosted on **Vercel** (`quiz.yourdomain.com`).
- **Backend**: Java 21 + Spring Boot 3.4.3 REST API hosted on **Render** or **Railway** (`api.yourdomain.com`) via `backend/Dockerfile`.
- **Database**: Managed **MySQL 8.0** (private network / restricted IP allowlist, TLS enabled) with **Flyway** migrations `V1`–`V9`.
- **Email**: **Brevo SMTP** (`smtp-relay.brevo.com:587`) for student OTPs, faculty invitations, and password resets.

---

## 2. Database Deployment (MySQL 8)
1. Provision a managed MySQL 8 instance (do not expose port 3306 publicly without IP allowlisting/private networking).
2. Create the database and least-privilege application user:
   ```sql
   CREATE DATABASE quiz_management_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'quiz_app'@'%' IDENTIFIED BY '<STRONG_RANDOM_PASSWORD>';
   GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON quiz_management_system.* TO 'quiz_app'@'%';
   FLUSH PRIVILEGES;
   ```
3. On first startup, Spring Boot (`SPRING_PROFILES_ACTIVE=prod`) automatically executes Flyway migrations `V1`–`V9`. Never run destructive manual DDL in production.

---

## 3. Backend Deployment (Render / Railway)
Deploy using `backend/Dockerfile` from the repository root. Configure these environment variables in the hosting provider dashboard:
- `SPRING_PROFILES_ACTIVE=prod`
- `DB_URL=jdbc:mysql://<host>:3306/quiz_management_system?useSSL=true&serverTimezone=UTC`
- `DB_USERNAME=quiz_app`
- `DB_PASSWORD=<STRONG_RANDOM_PASSWORD>`
- `JWT_SECRET=<MIN_32_BYTE_RANDOM_SECRET>` (application fails fast in `prod` if left at the dev default)
- `APP_COOKIE_SECURE=true`
- `APP_COOKIE_SAME_SITE=None` (required when frontend and backend are on different subdomains/origins)
- `FRONTEND_URL=https://quiz.yourdomain.com`
- `CORS_ALLOWED_ORIGINS=https://quiz.yourdomain.com`
- `MAIL_HOST=smtp-relay.brevo.com`
- `MAIL_PORT=587`
- `MAIL_USERNAME=<BREVO_SMTP_LOGIN>`
- `MAIL_PASSWORD=<BREVO_SMTP_KEY>`
- `MAIL_FROM=noreply@yourdomain.com`
- `ADMIN_BOOTSTRAP_NAME=Platform Super Admin`
- `ADMIN_BOOTSTRAP_EMAIL=<INITIAL_ADMIN_EMAIL>`
- `ADMIN_BOOTSTRAP_PASSWORD=<STRONG_INITIAL_ADMIN_PASSWORD>`

Health check URL: `GET https://api.yourdomain.com/api/v1/health` (or `/actuator/health`, which hides internal details in `prod`).

---

## 4. Frontend Deployment (Vercel)
1. Import the GitHub repository in Vercel and set **Root Directory** to `frontend`.
2. Build Command: `npm run build` | Output Directory: `dist`.
3. Set Environment Variable: `VITE_API_BASE_URL=https://api.yourdomain.com/api/v1`.
4. `frontend/vercel.json` configures SPA rewrites and immutable caching for `/assets/*`.

---

## 5. Custom Domain & SSL/HTTPS Setup
1. **Frontend (`quiz.yourdomain.com`)**: Add CNAME pointing to Vercel's DNS target; Vercel provisions automatic TLS/HTTPS.
2. **Backend (`api.yourdomain.com`)**: Add CNAME pointing to your Render/Railway service hostname; hosting provider issues managed TLS certificates.
3. Verify `CORS_ALLOWED_ORIGINS` and `FRONTEND_URL` match `https://quiz.yourdomain.com` exactly (no trailing slash).

---

## 6. Automated Backups & Disaster Recovery
- **Schedule**: Daily automated snapshots via managed MySQL provider + pre-deployment `mysqldump`:
  ```bash
  mysqldump -h <host> -u quiz_app -p --single-transaction --routines --triggers quiz_management_system > backup_$(date +%F).sql
  ```
- **Retention**: 30 daily snapshots (minimum 7 days point-in-time recovery if supported by provider).
- **Targets**: RPO <= 24 hours (or <= 5 min with PITR binlogs); RTO <= 1 hour.
- **Restore**: Provision clean MySQL 8 schema and restore from encrypted backup (`mysql -h <host> -u quiz_app -p quiz_management_system < backup.sql`), then verify Flyway `flyway_schema_history`.

---

## 7. Monitoring & Rollback
- **Monitoring**: Configure external uptime checks (e.g., BetterStack / UptimeRobot) on `GET /api/v1/health` and Vercel frontend URL; inspect Render/Railway structured logs for 5xx errors, auth failures, and SMTP warnings.
- **Rollback**:
  - **Frontend**: Instant rollback to previous deployment in Vercel Deployments dashboard.
  - **Backend**: Re-deploy previous immutable Docker image / commit in Render/Railway. Because Flyway migrations `V1`–`V9` are additive, previous builds remain schema-compatible in most cases; restore from backup only if a schema rollback is strictly required.
