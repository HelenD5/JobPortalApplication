# JobPortalApplication - Multi-Company Enterprise Job Portal

A full-stack multi-company Job Portal built with **Spring Boot 4.1.1** (Java 17), **MySQL**, **Spring Security + JWT**, and **React + Vite**.

---

## Key Features

### Multi-Company Isolation
- Recruiters belong to exactly one company.
- Recruiters from Company A can **never** access, view, or modify Company B's jobs, applicants, applications, or PDF resumes.

### Role-Based Authorization
1. **APPLICANT**:
   - Register, login, and manage profile (skills, education, experience).
   - Upload & replace PDF resumes.
   - Search & filter published jobs by keyword, location, employment type, and experience.
   - Apply to jobs with an uploaded PDF resume and track status (`APPLIED`, `UNDER_REVIEW`, `SHORTLISTED`, `INTERVIEW`, `SELECTED`, `REJECTED`).
   - **Privacy Policy**: Applicants never see their internal skill-matching score.
2. **RECRUITER**:
   - Manage company profile.
   - Create, edit, publish, close, and delete jobs for their company.
   - View applicants automatically ranked by skill-matching percentage, download PDF resumes, and update candidate statuses.
3. **ADMIN**:
   - Platform analytics dashboard (users, companies, jobs, active jobs, applications).
   - Manage companies (`ACTIVE`, `PENDING`, `SUSPENDED`), audit platform users, and audit all job postings.
   - *Public admin registration is disabled; the admin account is seeded on startup strictly from environment variables.*

---

## Tech Stack

- **Backend:** Java 17, Spring Boot 4.1.1, Spring WebMVC, Spring Data JPA / Hibernate, Spring Security, JJWT (0.12.5), MySQL Connector/J, Lombok, Maven
- **Frontend:** React 19, Vite, React Router DOM, Axios (with JWT interceptor & 401 auto-logout), Lucide React, CSS

---

## Environment Variables

Copy `.env.example` (backend) and `frontend/.env.example` (frontend) and configure your values locally or in your cloud provider. **Never commit real secrets or passwords.**

### Backend Environment Variables

| Variable | Description |
| :--- | :--- |
| `DB_URL` | JDBC MySQL URL (e.g. `jdbc:mysql://localhost:3306/job_portal?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`) |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | Random secret key (minimum 32 characters) |
| `CORS_ALLOWED_ORIGINS` | Comma-separated frontend origins (e.g. `https://your-app.vercel.app,http://localhost:5173`) |
| `ADMIN_USERNAME` | Initial admin display name (default: `admin`) |
| `ADMIN_EMAIL` | Initial admin login email (seeded if unset in DB) |
| `ADMIN_PASSWORD` | Initial admin password |
| `SEED_DEMO_DATA` | Optional (`true`/`false`, default `false`) to seed a demo company/recruiter/applicant |
| `DEMO_RECRUITER_EMAIL` / `DEMO_RECRUITER_PASSWORD` | Optional demo recruiter credentials (used when `SEED_DEMO_DATA=true`) |
| `DEMO_APPLICANT_EMAIL` / `DEMO_APPLICANT_PASSWORD` | Optional demo applicant credentials (used when `SEED_DEMO_DATA=true`) |

### Frontend Environment Variables (`frontend/`)

| Variable | Description |
| :--- | :--- |
| `VITE_API_URL` | Backend API base URL ending in `/api` (e.g. `http://localhost:8080/api`) |

---

## Running Locally

### 1. Start Spring Boot Backend
Ensure MySQL is running with a database named `job_portal` and the backend environment variables set, then run:
```bash
# Windows (Maven Wrapper)
.\mvnw.cmd spring-boot:run
```
Backend runs at `http://localhost:8080` (health check: `GET /api/health`).

### 2. Start React Frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend runs at `http://localhost:5173`.

---

## Free Cloud Deployment Architecture

- **Frontend:** Vercel (`frontend/` root directory, set `VITE_API_URL=https://<your-render-service>.onrender.com/api`). Includes `frontend/vercel.json` for SPA route rewrites.
- **Backend:** Render Web Service (Docker runtime using the root `Dockerfile`, set backend environment variables above).
- **Database:** Free managed MySQL (e.g. Aiven or TiDB Cloud Serverless), passing the SSL JDBC URL in `DB_URL`.

---

## API Overview

- **Health:** `GET /api/health`
- **Auth:** `POST /api/auth/register`, `POST /api/auth/login`
- **Jobs:** `GET /api/jobs`, `GET /api/jobs/{id}`, `POST /api/jobs`, `PUT /api/jobs/{id}`, `DELETE /api/jobs/{id}`
- **Applications:** `POST /api/applications`, `GET /api/applications/my`, `GET /api/jobs/{jobId}/applications`, `PUT /api/applications/{id}/status`
- **Resumes:** `POST /api/resumes`, `GET /api/resumes/my`, `GET /api/resumes/{id}/download`
- **Admin:** `GET /api/admin/dashboard`, `GET /api/admin/companies`, `PUT /api/admin/companies/{id}/status`, `GET /api/admin/users`, `GET /api/admin/jobs`
