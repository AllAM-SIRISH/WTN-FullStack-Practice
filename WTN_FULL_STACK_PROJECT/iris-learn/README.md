# Iris Learn – Learning Management System (LMS)

A complete, industry-level full-stack Learning Management System engineered with **React + Vite**, **Java 21 + Spring Boot 3.3 Microservices**, **Spring Cloud Gateway**, **Netflix Eureka**, **Apache Kafka**, and **MySQL 8** (database-per-service).

## Key Features
- **3 Roles & Secure Auth:** Student, Instructor (invite-code controlled), and bootstrapped Admin with JWT, BCrypt, refresh-token rotation, revocation on logout, and RBAC.
- **10 Independent Microservices:** Eureka Discovery, API Gateway, Auth, User, Course, Enrollment, Content, Assessment, Certificate, and Notification.
- **Real Media Handling:** Video uploads with HTTP 206 Range streaming, PDF/document downloads, and strict path-traversal/MIME validation.
- **Assessments & Auto-Grading:** Assignments with file uploads, late detection, instructor grading, and timed MCQ quizzes (answer keys hidden from students before submission).
- **Automated PDF Certificates:** Real OpenPDF certificate generation triggered via Kafka `COURSE_COMPLETED` events or verified on-demand endpoint, with public ID verification (`/verify`).
- **Event-Driven Notifications:** Transactional outbox pattern publishing 10 domain events over Apache Kafka with idempotent consumers.
- **Modern Responsive UI:** Bootstrap 5 + Recharts SaaS dashboards for Student, Instructor, and Admin workflows.

## Quick Start (Docker Compose)
```powershell
Copy-Item .env.example .env
# Edit .env with strong local secrets
.\scripts\start-project.ps1
.\scripts\health-check.ps1
```
- **Frontend:** http://localhost:5173
- **API Gateway:** http://localhost:8080
- **Eureka Dashboard:** http://localhost:8761
- **Swagger UIs:** `http://localhost:<service-port>/swagger-ui.html` (ports `8081`–`8088`)

## Demo Accounts (Seeded by AuthService on startup)
| Role | Email | Password |
|---|---|---|
| Admin | Configured via `ADMIN_EMAIL` (default `admin@irislearn.local`) | Configured via `ADMIN_PASSWORD` |
| Instructor | `instructor@irislearn.local` | `Instructor@123!` |
| Student | `student@irislearn.local` | `Student@123!` |

## Documentation Index
- [ARCHITECTURE.md](ARCHITECTURE.md) — Microservices diagram, ports, progress formula, security design
- [DATABASE_DESIGN.md](DATABASE_DESIGN.md) — ER diagram, schema ownership, outbox/idempotency
- [API_DOCUMENTATION.md](API_DOCUMENTATION.md) — Complete REST endpoint catalog & Kafka event contracts
- [INSTALLATION_GUIDE.md](INSTALLATION_GUIDE.md) — Docker & manual Windows setup instructions
- [USER_MANUAL.md](USER_MANUAL.md) — Step-by-step guide for Admin, Instructor, and Student
- [DEVELOPER_GUIDE.md](DEVELOPER_GUIDE.md) — Extending services, security & event conventions
- [PROJECT_REPORT.md](PROJECT_REPORT.md) — Academic project submission report
- [DEMO_SCRIPT.md](DEMO_SCRIPT.md) — Live demo walkthrough & video recording script
- [TESTING_REPORT.md](TESTING_REPORT.md) — Actual executed test & build verification report
- [TROUBLESHOOTING.md](TROUBLESHOOTING.md) — Fixes for common setup issues
