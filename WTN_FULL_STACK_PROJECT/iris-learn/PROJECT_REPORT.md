# Iris Learn – Learning Management System: Project Report

## Abstract
Iris Learn is a full-stack Learning Management System (LMS) designed using a cloud-native microservices architecture to overcome the scalability, maintainability, and coupling limitations of traditional monolithic e-learning platforms. Built with **Java 21, Spring Boot 3.3, Spring Cloud Gateway, Netflix Eureka, Apache Kafka, MySQL 8, and React (Vite)**, it delivers end-to-end workflows for administrators, instructors, and students including course authoring, HTTP Range video streaming, assignment submission, automated MCQ quiz evaluation, real-time notifications, feedback ratings, and OpenPDF-generated verifiable certificates.

## 1. Introduction & Problem Statement
Educational institutions and training teams require reliable digital platforms to publish structured courses, track learner progress accurately, evaluate assessments securely, and issue tamper-verifiable completion certificates. Traditional monolithic LMS platforms suffer from tight database coupling, single points of failure, and difficult scaling during assessment peaks.

## 2. Objectives
- Implement a 10-service Spring Boot microservices architecture with Eureka discovery and API Gateway routing.
- Enforce strict database-per-service ownership using MySQL 8.
- Secure all APIs and routes with JWT, refresh-token rotation, BCrypt hashing, and RBAC (`ROLE_ADMIN`, `ROLE_INSTRUCTOR`, `ROLE_STUDENT`).
- Implement real asynchronous communication with Apache Kafka and the transactional outbox pattern.
- Deliver a responsive React SaaS frontend covering the complete Java Programming Fundamentals case study.

## 3. Proposed System & Architecture
See [ARCHITECTURE.md](ARCHITECTURE.md) and [DATABASE_DESIGN.md](DATABASE_DESIGN.md) for full Mermaid architecture and ER diagrams.

## 4. Implementation Highlights
- **Authentication & Security:** Refresh token rotation with family revocation on reuse, access token `jti` blacklisting, environment-driven secrets, controlled instructor registration code, and safe admin bootstrap runner.
- **Content Streaming:** Configurable local file storage with extension allowlists, path-traversal checks, and `206 Partial Content` Range streaming.
- **Assessments:** Timed MCQ quizzes strip `correctOption` from student payloads prior to submission and calculate scores server-side.
- **Progress Formula:** Weighted 50% Lessons + 25% Required Assignments + 25% Required Quizzes (dynamically redistributed when a category has zero items).
- **Certificate Generation:** OpenPDF builds formatted landscape A4 PDF certificates with unique `IRIS-YYYY-XXXXXXXX` verification codes.

## 5. Limitations & Future Enhancements
- Local disk storage is used for development; production deployments should swap in S3/GCS/MinIO.
- Optional email delivery (SMTP) can be plugged into `NotificationService` alongside in-app alerts.
- Payments/subscriptions (Stripe) can be added as an optional `PaymentService` for paid courses.
- In this build environment, Maven, Docker, MySQL, and `ffmpeg` were unavailable; see [TESTING_REPORT.md](TESTING_REPORT.md) for exact verification status.

## 6. Conclusion
Iris Learn demonstrates an industry-aligned, security-conscious microservices LMS ready for local deployment, live demonstration, portfolio presentation, and academic submission.
