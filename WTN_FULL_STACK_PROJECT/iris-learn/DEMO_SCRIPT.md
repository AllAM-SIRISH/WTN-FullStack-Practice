# Iris Learn — Demo Script & Video Recording Plan

**Target Duration:** ~8–10 minutes (OBS Studio, 1080p 30fps MP4)

| Scene | Time | Screen / Action | Narration Summary |
|---|---|---|---|
| 1. Intro & Architecture | 0:00–1:00 | Landing page + `ARCHITECTURE.md` diagram | Introduce Iris Learn: 10 Spring Boot microservices, React + Vite UI, MySQL 8, Apache Kafka. |
| 2. Discovery & Gateway | 1:00–1:45 | Eureka UI (`:8761`) + Swagger UI (`:8081–8088`) | Show all registered services and OpenAPI specs. |
| 3. Instructor Registration & Course | 1:45–3:30 | `/register/instructor` → `/instructor` → Course Builder | Create *Java Programming Fundamentals*, add modules, upload video/PDF, create assignment & quiz, publish. |
| 4. Student Enrollment & Learning | 3:30–5:30 | `/register` → `/courses` → Learning Studio | Enroll, stream video lesson, download PDF, mark lessons complete, watch progress bar climb. |
| 5. Assessment & Grading | 5:30–6:45 | Assignments tab & Quizzes tab | Submit assignment file, attempt timed quiz (note answer keys are hidden in DevTools), view auto-graded score. |
| 6. Certificate & Verification | 6:45–7:45 | `/student/certificates` → download PDF → `/verify` | Show OpenPDF certificate, download it, verify its ID publicly on `/verify`. |
| 7. Feedback & Kafka Alerts | 7:45–8:30 | Feedback tab → `/student/notifications` | Submit 5-star review, display Kafka-generated notifications for enrollment, quiz, completion, certificate. |
| 8. Admin & Security | 8:30–9:30 | `/admin` + attempt `/admin` as student | Show Admin KPI charts, user activation toggle, and `Access Denied` when student visits `/admin`. |
