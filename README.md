# Smart Job Application Tracker

Stop losing track of where you applied. Manage every stage from wishlist to offer, reuse saved resumes across applications, monitor response rates, and get automated email reminders before interviews.

## Features
- **Auth & Data Isolation:** Stateless JWT authentication with BCrypt password hashing; every user only sees and manages their own applications and resumes.
- **Application Tracking:** Add, edit, delete, search, filter by status (`WISHLIST`, `APPLIED`, `ASSESSMENT`, `INTERVIEW`, `OFFER`, `REJECTED`), sort, and paginate applications with notes, location, salary range, and job links.
- **Pipeline Analytics:** Live summary metrics (total, applied, assessment, interviews, offers, rejected, and response rate) served from `/api/v1/applications/summary`.
- **Reusable Resume Library:** Upload a resume (`.pdf`, `.doc`, `.docx`) once with a label, attach it to multiple applications, and download it directly from the dashboard.
- **Interview Email Reminders:** Schedule email alerts in IST (`Asia/Kolkata`) with custom round details, timings, and meeting links via `JavaMailSender`.

## Tech Stack
- **Frontend:** React 18, Vite 6, Tailwind CSS v4, React Router, Axios
- **Backend:** Java 17, Spring Boot 4.1.4, Spring Security (JWT), Spring Data JPA, JavaMailSender
- **Database:** MySQL 8

## Project Structure
```text
smart-job-tracker/
├── backend/                  # Spring Boot REST API (Maven)
│   └── src/main/java/com/jobtracker/
│       ├── config/           # Security & CORS config
│       ├── controller/       # Health, Auth, Applications, Resumes
│       ├── dto/              # Request & Response records
│       ├── entity/           # User, JobApplication, Resume
│       ├── exception/        # Global error handling
│       ├── repository/       # Spring Data JPA repositories
│       ├── security/         # JWT service & auth filter
│       └── service/          # Business logic & scheduled email reminders
└── frontend/                 # React + Vite + Tailwind CSS v4 UI
    └── src/
        ├── api/              # Resume upload/download helpers
        ├── components/       # ApplicationModal, ResumeSelectorField, StatusBadge
        ├── context/          # AuthContext
        ├── pages/            # LoginPage, RegisterPage, DashboardPage
        └── services/         # Axios API client with JWT interceptor
```

## Response Rate Formula
Saved (`WISHLIST`) roles are excluded from the denominator so drafts don't dilute your rate:

$$
\text{Response Rate (\%)} = \left(\frac{\text{ASSESSMENT} + \text{INTERVIEW} + \text{OFFER} + \text{REJECTED}}{\text{TOTAL} - \text{WISHLIST}}\right) \times 100
$$

If there are no submitted applications yet, the API returns `0.0%`. Otherwise it rounds to one decimal place.

## Key API Endpoints
| Method | Endpoint | Description | Auth Required |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/health` | Health check (`status: UP`) | No |
| `POST` | `/api/v1/auth/register` | Create a new user account | No |
| `POST` | `/api/v1/auth/login` | Authenticate and receive a JWT | No |
| `GET` | `/api/v1/applications` | Paginated, searchable, filterable list | Yes |
| `POST` | `/api/v1/applications` | Create a job application | Yes |
| `PUT` | `/api/v1/applications/{id}` | Update an application | Yes |
| `DELETE` | `/api/v1/applications/{id}` | Delete an application | Yes |
| `GET` | `/api/v1/applications/summary` | Pipeline counts & response rate | Yes |
| `GET` | `/api/v1/resumes` | List saved resumes for current user | Yes |
| `POST` | `/api/v1/resumes` | Upload a resume (`multipart/form-data`) | Yes |
| `GET` | `/api/v1/resumes/{id}/download` | Download a saved resume | Yes |

## Local Setup

### 1. Database (MySQL)
Create the database and local user in MySQL:
```sql
CREATE DATABASE IF NOT EXISTS job_tracker_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'job_tracker_user'@'localhost' IDENTIFIED BY 'change_me_local_password';
GRANT ALL PRIVILEGES ON job_tracker_db.* TO 'job_tracker_user'@'localhost';
FLUSH PRIVILEGES;
```

### 2. Backend (`backend/`)
Set these environment variables (via your terminal or IntelliJ **Run → Edit Configurations → Environment variables**):
```env
DB_HOST=localhost
DB_PORT=3306
DB_NAME=job_tracker_db
DB_USERNAME=job_tracker_user
DB_PASSWORD=change_me_local_password
JWT_SECRET=a_very_long_random_secret_key_for_hs256_signing_at_least_32_bytes
MAIL_APP_PASSWORD=your_gmail_app_password
```

Run `SmartJobTrackerBackendApplication` from IntelliJ, or from `backend/`:
```powershell
.\mvnw.cmd spring-boot:run
```
Verify it is running at: `http://localhost:8080/api/v1/health`

### 3. Frontend (`frontend/`)
```powershell
cd frontend
npm install
npm run dev
```
Open: `http://localhost:5173`

## Deployment Notes
- **Frontend:** Ready to deploy on Vercel (set `VITE_API_BASE_URL` to your deployed backend URL).
- **Backend & Storage:** If hosting the backend on a free container tier (such as Render), note that local disk uploads (`uploads/resumes/`) are ephemeral across redeploys and outbound SMTP ports (`25`, `465`, `587`) are typically restricted—for production email reminders, swap Gmail SMTP for an HTTP email API (such as Resend or Brevo).
