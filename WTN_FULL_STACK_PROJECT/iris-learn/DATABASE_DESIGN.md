# Iris Learn — Database Design (Database-per-Service)

Each microservice exclusively owns its MySQL 8 database schema. Cross-service relationships reference scalar IDs (`user_id`, `course_id`, etc.) and stay synchronized via REST calls and Kafka domain events.

## Logical ER Diagram

```mermaid
erDiagram
    AUTH_USERS ||--o{ USER_ROLES : has
    AUTH_USERS ||--o{ REFRESH_TOKENS : owns
    COURSES ||--o{ COURSE_MODULES : contains
    COURSE_MODULES ||--o{ LESSONS : contains
    COURSES ||--o{ COURSE_FEEDBACK : receives
    ENROLLMENTS ||--o{ LESSON_PROGRESS : tracks
    ASSIGNMENTS ||--o{ ASSIGNMENT_SUBMISSIONS : collects
    QUIZZES ||--o{ QUIZ_QUESTIONS : includes
    QUIZZES ||--o{ QUIZ_ATTEMPTS : records
    CERTIFICATES {
        bigint id PK
        varchar certificate_code UK
        bigint student_id
        bigint course_id
        decimal completion_score
        date issue_date
    }
    NOTIFICATIONS {
        bigint id PK
        bigint user_id
        varchar event_type
        varchar title
        boolean is_read
    }
```

## Full DDL Reference
See [database/schema.sql](database/schema.sql) and [infrastructure/mysql/init-databases.sql](infrastructure/mysql/init-databases.sql).

## Transactional Outbox & Idempotency
- Producer services (`auth-service`, `course-service`, `enrollment-service`, `assessment-service`) write domain events into their local `outbox_events` table inside the **same DB transaction** as domain mutations. A scheduled relay publishes pending events to Apache Kafka.
- Consumer services (`user-service`, `certificate-service`, `notification-service`) persist processed `event_id` keys inside `processed_events` to guarantee idempotent handling.
