# Smart Job Application Tracker

A personal web app to keep track of job applications in one place—without drowning in spreadsheets. Track every stage from wishlist to offer, reuse saved resumes across applications, monitor your response rate, and get automated email reminders before interviews.

## Features
- **Auth & Data Isolation:** Stateless JWT authentication with BCrypt password hashing; every user only sees their own applications and resumes.
- **Application Tracking:** Add, edit, delete, search, filter by status, sort, and paginate applications with notes, salary range, location, and job links.
- **Pipeline Analytics:** Live summary metrics (total, interviews, offers, response rate) from `/api/v1/applications/summary`.
- **Reusable Resume Library:** Upload a resume once with a label, attach it to multiple applications, and download it directly from the dashboard.
- **Interview Email Reminders:** Schedule email alerts (IST) with round details and meeting links for upcoming interviews.

## Tech Stack
- **Frontend:** React 18, Vite 6, Tailwind CSS v4, React Router, Axios
- **Backend:** Java 17, Spring Boot 4.1.4, Spring Security (JWT), Spring Data JPA, JavaMailSender
- **Database:** MySQL 8

## Local Setup

### 1. Database (MySQL)
```sql
CREATE DATABASE IF NOT EXISTS job_tracker_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'job_tracker_user'@'localhost' IDENTIFIED BY 'change_me_local_password';
GRANT ALL PRIVILEGES ON job_tracker_db.* TO 'job_tracker_user'@'localhost';
FLUSH PRIVILEGES;
