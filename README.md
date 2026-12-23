# Smart Job Application Tracker (Phases 1–6)

Full-stack job application tracking platform built with **Java 17**, **Spring Boot 4.1.4**, **Spring Security + JWT**, **MySQL**, **React 18**, **Vite 6**, and **Tailwind CSS v4**.

## What's Included (Phases 1–6)
- **Phase 1 — Setup:** Monorepo (`backend/` + `frontend/`), YAML env-var configuration, `/api/v1/health`.
- **Phase 2 — Backend CRUD:** `User` & `JobApplication` entities, JPA repositories, services, DTOs, validation, global exception handling, and REST controllers.
- **Phase 3 — Frontend Integration:** React Router, Axios API client with JWT interceptor, responsive dark UI.
- **Phase 4 — Authentication & Authorization:** BCrypt password hashing, stateless JWT authentication (`POST /api/v1/auth/register`, `POST /api/v1/auth/login`), user-scoped data isolation.
- **Phase 5 — Search, Filter, Pagination & Notes:** Filter by status, search by company/role, sort & paginate, edit/delete applications.
- **Phase 6 — Analytics Dashboard:** Live pipeline metrics (total, applied, interviewing, offers, rejected, response rate) from `/api/v1/applications/summary`.

## Quick Start

### 1. MySQL Database
```sql
CREATE DATABASE IF NOT EXISTS job_tracker_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'job_tracker_user'@'localhost' IDENTIFIED BY 'change_me_local_password';
GRANT ALL PRIVILEGES ON job_tracker_db.* TO 'job_tracker_user'@'localhost';
FLUSH PRIVILEGES;
```

### 2. Backend (`backend/`)
Set environment variables (or configure them in IntelliJ IDEA → Run/Debug Configurations → Environment variables):
- `DB_HOST=localhost`
- `DB_PORT=3306`
- `DB_NAME=job_tracker_db`
- `DB_USERNAME=job_tracker_user`
- `DB_PASSWORD=change_me_local_password`
- `JWT_SECRET=a_very_long_random_secret_key_for_hs256_signing_at_least_32_bytes`

Run via IntelliJ (`SmartJobTrackerBackendApplication`) or Maven (`mvn spring-boot:run`).
Health check: `http://localhost:8080/api/v1/health`

### 3. Frontend (`frontend/`)
```powershell
cd frontend
npm install
npm run dev
```
Open: `http://localhost:5173`
