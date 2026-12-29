# Iris Learn — Developer Guide

## Monorepo Layout
- `backend/` — Maven multi-module reactor containing 10 independent Spring Boot 3.3.5 / Java 21 services.
- `frontend/iris-learn-ui/` — React 18 + Vite 5 + Bootstrap 5 + Recharts SPA.
- `database/` — Consolidated reference DDL (`schema.sql`), seed SQL (`seed-data.sql`), migrations.
- `infrastructure/` — `docker-compose.yml`, MySQL init script, Kafka topic bootstrap script.
- `sample-course/java-programming/` — Sample Java 21 code, syllabus, assignment brief, quiz bank, video scripts.
- `testing/` — Postman collection and Playwright E2E specs.
- `scripts/` — Windows PowerShell helper scripts.

## Key Engineering Patterns
1. **Database-per-Service:** Every microservice has its own MySQL database schema (`iris_*_db`).
2. **Transactional Outbox:** Critical state changes write to `outbox_events` atomically; a `@Scheduled` relay publishes to Kafka.
3. **Consumer Idempotency:** Kafka listeners check and insert `event_id` in `processed_events`.
4. **Centralized + Decentralized JWT Auth:** API Gateway validates JWT centrally and downstream services re-verify JWT signatures and `@PreAuthorize` roles.
5. **No Raw Entities Exposed:** APIs return DTOs/projections where sensitive fields exist (e.g., quiz answer keys, password hashes, token hashes).
6. **File Safety:** Upload handlers sanitize filenames (`Path.of(...).getFileName()`), enforce extension allowlists, and verify normalized paths stay inside configured storage directories.
