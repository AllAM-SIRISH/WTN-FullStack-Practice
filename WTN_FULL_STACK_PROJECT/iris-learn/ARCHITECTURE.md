# Iris Learn — System Architecture

## Microservices Overview

```mermaid
flowchart LR
    UI["React + Vite UI (:5173)"] --> GW["API Gateway (:8080)\nJWT Validation & CORS"]
    GW --> EU["Eureka Server (:8761)"]
    GW --> AUTH["Auth Service (:8081)"]
    GW --> USER["User Service (:8082)"]
    GW --> COURSE["Course Service (:8083)"]
    GW --> ENROLL["Enrollment Service (:8084)"]
    GW --> CONTENT["Content Service (:8085)"]
    GW --> ASSESS["Assessment Service (:8086)"]
    GW --> CERT["Certificate Service (:8087)"]
    GW --> NOTIF["Notification Service (:8088)"]

    AUTH --> DB1[("iris_auth_db")]
    USER --> DB2[("iris_user_db")]
    COURSE --> DB3[("iris_course_db")]
    ENROLL --> DB4[("iris_enrollment_db")]
    CONTENT --> DB5[("iris_content_db")]
    ASSESS --> DB6[("iris_assessment_db")]
    CERT --> DB7[("iris_certificate_db")]
    NOTIF --> DB8[("iris_notification_db")]

    AUTH -- Outbox --> KAFKA[("Apache Kafka\nEvent Bus")]
    COURSE -- Outbox --> KAFKA
    ENROLL -- Outbox --> KAFKA
    ASSESS -- Outbox --> KAFKA
    CERT --> KAFKA

    KAFKA --> USER
    KAFKA --> ENROLL
    KAFKA --> CERT
    KAFKA --> NOTIF
```

## Service Catalog
| Service | Port | Primary Responsibility | Owned Schema |
|---|---|---|---|
| `eureka-server` | 8761 | Service registry & discovery dashboard | None |
| `api-gateway` | 8080 | Single entrypoint, routing, CORS, JWT filter | None |
| `auth-service` | 8081 | Registration, login, JWT/refresh rotation, logout | `iris_auth_db` |
| `user-service` | 8082 | User profiles, avatars, admin user management | `iris_user_db` |
| `course-service` | 8083 | Courses, modules, lessons, ratings & feedback | `iris_course_db` |
| `enrollment-service` | 8084 | Enrollment, lesson completion, progress formula | `iris_enrollment_db` |
| `content-service` | 8085 | Video/PDF uploads, Range streaming, downloads | `iris_content_db` |
| `assessment-service` | 8086 | Assignments, submissions, quizzes, auto-grading | `iris_assessment_db` |
| `certificate-service` | 8087 | Eligibility check, OpenPDF generation, verification | `iris_certificate_db` |
| `notification-service` | 8088 | Kafka consumer & in-app notification history | `iris_notification_db` |

## Progress Calculation Formula
```
Overall Progress % =
    (Lessons % * W_lesson + Assignments % * W_assign + Quizzes % * W_quiz)
    / (W_lesson + W_assign + W_quiz)
```
Where default weights are **50% Lessons**, **25% Required Assignments**, **25% Required Quizzes**. If a course has 0 items in a component, that weight is redistributed proportionally over active components so learners can always reach 100%.

## Security Architecture
- **BCrypt (strength 12)** password hashing.
- **JWT HS256/HS512** access tokens with unique `jti` for revocation on logout.
- **Opaque Refresh Token Rotation** with SHA-256 hashing and reuse detection (revokes entire token family).
- **Defense in Depth**: Gateway validates JWT AND every downstream microservice validates JWT + `@PreAuthorize` + ownership checks.
- **Answer Key Protection**: Quiz endpoints strip `correctOption` for students prior to submission.
- **Path Traversal Prevention**: All uploads and downloads normalize paths and enforce `target.startsWith(storageDir)`.
