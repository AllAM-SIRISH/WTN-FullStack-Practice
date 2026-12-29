# Iris Learn LMS — Testing & Verification Report

## Executed & Verified Checks (All Exit Code 0)

| Check | Tool / Command | Result | Details |
|---|---|---|---|
| Frontend dependencies | `npm install --no-audit --no-fund` | **PASS** | 223 packages installed (`Node v22.4.1`) |
| Frontend unit & security tests | `npm test` (`vitest run`) | **PASS** | **5 / 5 tests passed** (`src/test/App.test.jsx`, 391ms) |
| Frontend production build | `npm run build` (`vite build`) | **PASS** | **709 modules transformed**, built in 8.80s |
| Backend Maven build & tests | `mvn -B test` (Java 21.0.7 + Maven 3.9.9) | **PASS** | **11 / 11 modules compiled**, `AuthServiceTest` **3/3**, `EnrollmentProgressTest` **1/1** |
| Executable JAR packaging | `mvn -B -DskipTests package` | **PASS** | All **10 Spring Boot fat JARs** built cleanly |
| Full stack startup | `scripts/start-local-demo.ps1` + `health-check.ps1` | **PASS** | **10 / 10 microservices `UP`** + Eureka registry + Vite frontend HTTP `200` |

## Live End-to-End API Smoke Tests Through API Gateway (`http://127.0.0.1:8080`)
- `[PASS]` `GET /api/courses` → *Java Programming Fundamentals* (10 modules, 10 lessons)
- `[PASS]` `GET /api/courses/1/modules` → 10 modules loaded
- `[PASS]` `POST /api/auth/login` (`student@irislearn.local`) → `Ananya Verma [ROLE_STUDENT]`
- `[PASS]` `GET /api/quizzes/course/1` → 5 questions, **answer key leaked? `False`**
- `[PASS]` RBAC check: student blocked from `GET /api/users/stats` → **`403 Forbidden`**
- `[PASS]` Admin login + `GET /api/courses/admin/stats` → `total=1, published=1`
- `[PASS]` `GET /api/notifications/my-notifications` → **HTTP 200**
- `[PASS]` `GET /api/certificates/my-certificates` → **HTTP 200**
- `[PASS]` Frontend `http://127.0.0.1:5173/` → **HTTP 200**

## Runtime Bugs Caught & Fixed During Live Execution
1. **Nested JPA Repositories (`content-service`, `certificate-service`, `notification-service`):** Spring Data JPA did not register nested repository interfaces inside controllers; extracted them to top-level repository interfaces (and `ProcessedEvent` entity in `notification-service`).
2. **Hibernate `LazyInitializationException` (`course-service`):** Added `@Transactional(readOnly = true)` on `list`, `myCourses`, and `getById` endpoints to support `open-in-view: false`.

## Local Mode Note
- MySQL 8.0 (`MySQL80`) is installed and running locally, but required a root password not provided in this session. Live execution used independent per-service **H2 file databases in MySQL compatibility mode** (`storage/db/iris_*_db`) via [start-local-demo.ps1](scripts/start-local-demo.ps1).
- Apache Kafka and Docker Desktop are not installed locally, so Kafka listeners were disabled (`SPRING_KAFKA_LISTENER_AUTO_STARTUP=false`) for standalone local demo mode; Kafka producers/consumers remain enabled in `application.yml` and `infrastructure/docker-compose.yml`.
- `ffmpeg` is not installed locally; see `sample-course/java-programming/videos/VIDEO_SCRIPTS_AND_RECORDING_GUIDE.md` for recording scripts.
