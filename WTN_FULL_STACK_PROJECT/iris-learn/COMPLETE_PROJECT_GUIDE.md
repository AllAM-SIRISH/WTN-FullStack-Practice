# Complete Project Documentation & Technology Guide — Iris Learn (Java Full Stack LMS)

> Every file path, class name, table name, API endpoint, port, Docker container, and feature in this guide was inspected directly from the actual `iris-learn` source code. Items that are **not** yet implemented are explicitly flagged as **Gap / Recommended Improvement**.

---

## 1. Technologies Used in the Project

Iris Learn is a **microservices-based Learning Management System (LMS)** split into a **React Single-Page Application (SPA)** frontend, **10 independent Spring Boot microservices**, **MySQL 8** (one database per service), **Apache Kafka 3.8 (KRaft mode)** for asynchronous events, and **Docker Compose** for containerized execution.

### Frontend Stack
| Technology | Version | Purpose & Why It Is Used |
|---|---|---|
| **HTML5** | Standard | Page shell (`index.html`), semantic layout, and native `<video>` playback with `onEnded` completion events. |
| **CSS3** | Standard | Custom theme variables, gradients, sidebar, card hover animations, toast positioning, and mobile rules (`src/index.css`). |
| **JavaScript (ES2022 / JSX)** | ES Modules | All UI components, state logic, API calls, quiz timer, and anti-tab-switch proctoring logic. |
| **React.js** | `18.3.1` | Component-based UI framework that updates only changed DOM elements cleanly (virtual DOM). |
| **Vite** | `5.4.6` | Fast dev server, hot reload, proxy (`/api -> :8080`), and optimized production bundler (`dist/`). |
| **Bootstrap 5 & Bootstrap Icons** | `5.3.3` / `1.11.3` | Responsive grid, cards, tables, modals, accordions, forms, badges, and crisp vector icons. |
| **React Router DOM** | `6.26.2` | Client-side navigation between public pages, Student Portal, Instructor Portal, and Admin Portal. |
| **Axios** | `1.7.7` | HTTP client with automatic `Authorization: Bearer <JWT>` injection and automatic refresh-token retry on `401`. |
| **Recharts** | `2.12.7` | Interactive bar chart (Student learning progress) and pie chart (Admin user role distribution). |

### Backend Stack
| Technology | Version | Purpose & Why It Is Used |
|---|---|---|
| **Java** | `21` (LTS) | Modern strongly typed OOP language using `record` DTOs, text blocks, and pattern matching. |
| **Spring Boot** | `3.3.5` | Auto-configuration, embedded Tomcat (Netty for API Gateway), actuator health endpoints, dependency management. |
| **Spring Web / WebFlux** | `3.3.5` | REST controllers (`@RestController`) on the 8 domain services; reactive WebFlux inside `api-gateway`. |
| **Spring Data JPA + Hibernate 6** | `3.3.5` | Maps Java `@Entity` classes to MySQL tables and generates SQL (`findBy...`, `@Query`) with zero boilerplate. |
| **Spring Security 6** | `3.3.5` | Stateless filter chain, JWT authentication, and method-level RBAC (`@PreAuthorize`). |
| **JJWT** | `0.12.6` | Creates and cryptographically verifies HMAC-SHA signed JWT access tokens. |
| **BCrypt** | Built into Spring Security (strength `12`) | One-way salted password hashing so plaintext passwords are never stored. |
| **Bean Validation** | Jakarta Validation | Checks `@NotBlank`, `@Email`, `@Size`, `@Min`, `@Max`, `@Pattern` on incoming JSON DTOs. |
| **Spring Cloud Gateway** | `2023.0.3` | Single API entry point (`:8080`), CORS handling, centralized JWT validation, and Eureka load-balanced routing (`lb://SERVICE`). |
| **Netflix Eureka** | `2023.0.3` | Service registry (`:8761`) where microservices register themselves and discover each other by logical name. |
| **Apache Kafka + Spring Kafka** | `3.8.0` (KRaft, no Zookeeper) | Asynchronous event bus connecting services (e.g., `USER_REGISTERED`, `STUDENT_ENROLLED`, `COURSE_COMPLETED`). |
| **OpenPDF** | `2.0.3` | Generates real landscape A4 PDF completion certificates and formatted Java study guide PDFs. |
| **Springdoc OpenAPI / Swagger UI** | `2.6.0` | Auto-generates interactive REST API docs at `/swagger-ui.html`. |
| **Maven** | `3.9.9` | Multi-module build tool managing dependencies, compilation, tests, and executable fat JAR packaging. |

### Database, Infrastructure & Testing Tools
| Technology | Purpose |
|---|---|
| **MySQL 8.0** | Production-grade relational database running in Docker (`iris-mysql`, host port `3307` → container `3306`) with **8 independent schemas**. |
| **H2 Database** | Embedded fallback used for local non-Docker demo mode (`storage/db/iris_*_db` in MySQL compatibility mode). |
| **Docker & Docker Compose** | Packages and runs MySQL 8, Kafka 3.8, Eureka, API Gateway, 8 microservices, and Nginx React UI cleanly together. |
| **Nginx (`1.27-alpine`)** | Serves the built React static files (`dist/`) inside the `iris-frontend` container and proxies `/api/` to `api-gateway:8080`. |
| **JUnit 5 & Mockito** | Backend unit testing (`AuthServiceTest.java`, `EnrollmentProgressTest.java`). |
| **Vitest & React Testing Library** | Frontend unit/component/security smoke tests (`src/test/App.test.jsx`). |
| **Playwright** | Real Google Chrome end-to-end UI testing (`testing/e2e/iris-learn.spec.js` and live site audits). |
| **Postman Collection** | Importable REST testing suite (`testing/postman/Iris-Learn-LMS.postman_collection.json`). |
| **Python 3.11 + Pillow + `imageio-ffmpeg` + Windows `System.Speech`** | Offline generator used to create the 10 real narrated `1280×720` H.264/AAC `.mp4` video lessons. |

### How Components Communicate
```mermaid
flowchart LR
    U["Browser (Student / Instructor / Admin)"] --> FE["iris-frontend (:5173)\nReact + Nginx"]
    FE -->|"REST JSON / Multipart + Bearer JWT"| GW["api-gateway (:8080)\nJWT Filter + CORS + Routing"]
    GW <-->|"Discover service IPs"| EU["eureka-server (:8761)"]
    GW --> AUTH["auth-service (:8081)"]
    GW --> USER["user-service (:8082)"]
    GW --> COURSE["course-service (:8083)"]
    GW --> ENROLL["enrollment-service (:8084)"]
    GW --> CONTENT["content-service (:8085)"]
    GW --> ASSESS["assessment-service (:8086)"]
    GW --> CERT["certificate-service (:8087)"]
    GW --> NOTIF["notification-service (:8088)"]
    ENROLL -->|"REST (sync counts / auto-cert)"| COURSE
    ENROLL -->|"REST"| ASSESS
    ENROLL -->|"REST"| CERT
    CERT -->|"REST (verify eligibility)"| ENROLL
    AUTH & COURSE & ENROLL & ASSESS & CERT -->|"Outbox Events"| K[("Apache Kafka 3.8\nKRaft (:9092)")]
    K -->|"Idempotent Consumers"| USER & ENROLL & CERT & NOTIF
    AUTH & USER & COURSE & ENROLL & CONTENT & ASSESS & CERT & NOTIF --> DB[("MySQL 8 (:3306 internal / :3307 host)\n8 separate iris_*_db schemas")]
```

---

## 2. Frontend Technologies & Complete File Structure

Location: `iris-learn/frontend/iris-learn-ui/`

```text
frontend/iris-learn-ui/
├── Dockerfile                  # 2-stage build: Node 22 builds dist/, Nginx 1.27 serves it
├── index.html                  # HTML entry shell, meta tags, inline SVG favicon, <div id="root">
├── nginx.conf                  # Serves React SPA routes (try_files -> index.html) & proxies /api/
├── package.json                # npm scripts (dev, build, test, test:e2e) & dependencies
├── package-lock.json           # Exact locked dependency versions for reproducible installs
├── vite.config.js              # Vite plugins, port 5173, /api proxy, Vitest jsdom config
└── src/
    ├── main.jsx                # React bootstrap: mounts App inside BrowserRouter, AuthProvider, ToastProvider
    ├── App.jsx                 # Declares EVERY route (public, /student/*, /instructor/*, /admin/*)
    ├── index.css               # Design tokens (:root CSS vars), .btn-iris, .iris-card, .iris-sidebar, responsive CSS
    ├── api/
    │   └── client.js           # Axios instance, Bearer JWT header injection, 401 refresh-token rotation, extractError()
    ├── context/
    │   ├── AuthContext.jsx     # Global login/register/logout/hasRole state persisted in localStorage
    │   └── ToastContext.jsx    # Global toast notification stack (success, warning, danger, info)
    ├── components/
    │   ├── Navbar.jsx          # Top navigation bar (brand, Courses, Verify, About, Help, Dashboard, Logout)
    │   ├── ProtectedRoute.jsx  # Redirects unauthenticated users to /login; shows Access Denied for wrong roles
    │   ├── DashboardLayout.jsx # Shared dark sidebar + header + main content shell for all portals
    │   ├── CourseCard.jsx      # Reusable catalog card with fallback image, level badge, rating & View Course button
    │   └── UiStates.jsx        # Reusable LoadingSpinner and EmptyState components
    ├── pages/
    │   ├── LandingPage.jsx     # Public homepage with hero banner, feature cards, and featured live courses
    │   ├── CourseCatalogPage.jsx # Search bar, category & level filters, live GET /api/courses grid
    │   ├── CourseDetailPage.jsx  # Course syllabus accordion, reviews, instructor info, Enroll Now CTA
    │   ├── AuthPages.jsx       # LoginPage, RegisterStudentPage, RegisterInstructorPage, ForgotPasswordPage
    │   ├── StaticPages.jsx     # VerifyCertificatePage (public ID lookup), AboutPage, ContactPage
    │   ├── StudentPages.jsx    # Overview (Recharts BarChart), My Courses (Reset btn), Learning Studio (video onEnded auto-complete, 22 materials, authenticated PDF download, 5 assignments, 11 shuffled quizzes, anti-tab-switch modal, auto-cert banner, feedback), Certificates page
    │   ├── InstructorPages.jsx # Overview, Create Course, Course Builder (modules, lessons, uploads, assignments, quizzes + MCQs, enrolled students)
    │   ├── AdminPages.jsx      # Platform Overview (KPIs + Recharts PieChart), User Management, Course Moderation
    │   └── SharedPages.jsx     # Role-aware NotificationsPage (Kafka alerts, mark read) & ProfilePage
    └── test/
        ├── setup.js            # Loads @testing-library/jest-dom matchers
        └── App.test.jsx        # 5 Vitest + RTL tests (landing, login, password mismatch, RBAC block, verify page)
```

### How Key Frontend Flows Work
- **Routing & Protection:** `App.jsx` wraps `/student/*` in `<ProtectedRoute roles={['ROLE_STUDENT']}>`, `/instructor/*` in `['ROLE_INSTRUCTOR', 'ROLE_ADMIN']`, and `/admin/*` in `['ROLE_ADMIN']`.
- **Automatic Token Refresh:** `src/api/client.js` intercepts `401` responses, calls `POST /api/auth/refresh`, saves the new rotated token pair to `localStorage`, and seamlessly retries the original API request.
- **Anti-Tab-Switch Exam Proctoring:** Inside `StudentLearningPage` (`StudentPages.jsx`), starting a quiz attaches `visibilitychange`, `blur`, and `contextmenu` listeners. Leaving the tab increments a `useRef` counter (`tabWarningsRef`), shows a red modal (`1/3`, `2/3`), and auto-submits the quiz on violation `3/3`.
- **Automatic Video Completion:** `<video onEnded={handleVideoEnded}>` maps the finished video (`mod01`–`mod10`) to its matching module lesson and automatically calls `POST /api/progress/course/{courseId}/lessons/{lessonId}/complete` without requiring manual clicks.

---

## 3. Backend Technologies & Complete File Structure

Location: `iris-learn/backend/` (1 parent reactor POM + **10 independent Spring Boot microservices**).

### Purpose of Each Spring Layer (Package Pattern)
- **`entity/`:** Java classes annotated with `@Entity` and `@Table` — define the MySQL database tables and columns.
- **`repository/`:** Interfaces extending `JpaRepository<Entity, ID>` — provide CRUD, pagination, and derived SQL queries automatically.
- **`dto/`:** Immutable Java `record` classes used as request/response JSON contracts so raw database entities (like `passwordHash` or `correctOption`) are **never** leaked.
- **`service/`:** Business logic, calculations, transactions (`@Transactional`), cross-service REST calls, PDF generation, and outbox publishing.
- **`controller/`:** `@RestController` classes mapping HTTP URLs (`@GetMapping`, `@PostMapping`, etc.) to service/repository actions and returning `ResponseEntity`.
- **`security/`:** Stateless Spring Security filter chains (`SecurityConfig`), JWT parsing (`JwtService`, `JwtAuthFilter`), and role enforcement (`@PreAuthorize`).
- **`config/`:** Startup initializers (`AdminBootstrapRunner`, `CourseSeedRunner`, `AssessmentSeedRunner`).
- **`kafka/`:** `@KafkaListener` consumers processing asynchronous events with idempotency.
- **`exception/`:** `@RestControllerAdvice` turning exceptions into consistent JSON error responses (`GlobalExceptionHandler`).

### Every Backend Folder & File Explained

#### Parent Reactor
- `backend/pom.xml` — Parent Maven POM declaring Spring Boot `3.3.5`, Java `21`, Spring Cloud `2023.0.3`, JJWT `0.12.6`, Springdoc `2.6.0`, OpenPDF `2.0.3`, and all 10 `<module>`s.

#### 3.1 `eureka-server` (Port `8761` — Service Discovery)
- `Dockerfile` — Packages `target/eureka-server-1.0.0.jar` on `eclipse-temurin:21-jre-alpine`.
- `pom.xml` — Pulls `spring-cloud-starter-netflix-eureka-server` and Actuator.
- `EurekaServerApplication.java` — `@EnableEurekaServer` entrypoint.
- `application.yml` — Configures port `8761`, disables self-registration, exposes `/actuator/health`.

#### 3.2 `api-gateway` (Port `8080` — Single Entry Point)
- `Dockerfile`, `pom.xml` — Reactive Spring Cloud Gateway + Eureka Client + JJWT + Springdoc WebFlux.
- `ApiGatewayApplication.java` — `@EnableDiscoveryClient` entrypoint.
- `security/JwtAuthenticationGlobalFilter.java` — Runs before every route (order `-100`). Allows public paths (`/api/auth/login`, `/api/courses` GET, `/api/certificates/verify/**`, `/api/content/stream/**`, etc.); validates Bearer JWT on protected routes; forwards `X-Auth-User-Id`, `X-Auth-User-Email`, `X-Auth-User-Name`, and `X-Auth-User-Roles`.
- `application.yml` — Global CORS rules (`http://localhost:5173`) and route mappings to `lb://AUTH-SERVICE`, `lb://USER-SERVICE`, `lb://COURSE-SERVICE`, `lb://ENROLLMENT-SERVICE`, `lb://CONTENT-SERVICE`, `lb://ASSESSMENT-SERVICE`, `lb://CERTIFICATE-SERVICE`, and `lb://NOTIFICATION-SERVICE`.

#### 3.3 `auth-service` (Port `8081` — DB: `iris_auth_db`)
- `AuthServiceApplication.java` — Enables Discovery and `@EnableScheduling` (for outbox relay).
- `config/AdminBootstrapRunner.java` — Safely creates initial `ROLE_ADMIN` from env vars (`ADMIN_EMAIL`/`ADMIN_PASSWORD`) and demo instructor/student accounts if absent; enqueues registration events.
- `controller/AuthController.java` — Exposes `/api/auth/register/student`, `/register/instructor`, `/login`, `/refresh`, `/logout`, `/forgot-password`, `/reset-password`, `/validate`, and Admin `/admin/accounts` endpoints.
- `dto/AuthDtos.java` — Validated request/response Java records (`RegisterStudentRequest`, `RegisterInstructorRequest`, `LoginRequest`, `AuthResponse`, `UserSummary`, etc.).
- `entity/AuthUser.java` — Stores email, BCrypt `passwordHash`, `fullName`, `active`, `roles` (`user_roles`).
- `entity/RefreshToken.java` — SHA-256 `tokenHash`, `familyId` (for reuse detection), `expiresAt`, `revoked`.
- `entity/RevokedAccessToken.java` — Stores logged-out JWT `jti` IDs.
- `entity/PasswordResetToken.java` — Hashed single-use local demo reset token.
- `entity/OutboxEvent.java` — Transactional outbox table storing pending Kafka JSON events.
- `repository/*.java` — 5 JPA repositories (`AuthUserRepository`, `RefreshTokenRepository`, `RevokedAccessTokenRepository`, `PasswordResetTokenRepository`, `OutboxEventRepository`).
- `security/JwtService.java` — Generates/parses HS256/512 JWTs, opaque refresh tokens, and SHA-256 hashes.
- `security/JwtAuthFilter.java` — Parses JWT and checks `RevokedAccessTokenRepository` to block logged-out tokens.
- `security/SecurityConfig.java` — `BCryptPasswordEncoder(12)`, stateless policy, `/api/auth/admin/**` restricted to `ADMIN`.
- `service/AuthService.java` — Core auth business logic including refresh-token family revocation on reuse.
- `service/OutboxPublisherService.java` — Writes outbox rows atomically; `@Scheduled(fixedDelay = 3000)` publishes to Kafka topic `iris.user.events`.
- `exception/GlobalExceptionHandler.java` — Clean JSON responses for `400`, `401`, `403`, `404`.
- `src/test/.../AuthServiceTest.java` — 3 JUnit 5/Mockito unit tests.

#### 3.4 `user-service` (Port `8082` — DB: `iris_user_db`)
- `UserServiceApplication.java`, `application.yml`, `Dockerfile`, `pom.xml`
- `entity/UserProfile.java` — Profile data (`userId`, `email`, `fullName`, `role`, `bio`, `headline`, `phone`, `organization`, `profileImagePath`, `active`).
- `entity/ProcessedEvent.java` — Tracks handled Kafka `event_id`s for idempotency.
- `repository/UserProfileRepository.java`, `ProcessedEventRepository.java`
- `kafka/UserEventsConsumer.java` — Consumes `USER_REGISTERED` & `INSTRUCTOR_REGISTERED` from `iris.user.events` and auto-creates profiles.
- `security/SecurityConfig.java` — Validates JWT locally and exposes `CurrentUser` principal.
- `controller/UserController.java` — `/api/users/me`, `/me/avatar`, and Admin endpoints (`/api/users`, `/{id}/status`, `/{id}/role`, `/stats`).

#### 3.5 `course-service` (Port `8083` — DB: `iris_course_db`)
- `CourseServiceApplication.java`, `application.yml`, `Dockerfile`, `pom.xml`
- `config/CourseSeedRunner.java` — Seeds 4 categories + *Java Programming Fundamentals* (10 modules, 10 mandatory lessons).
- `entity/Course.java`, `CourseCategory.java`, `CourseModule.java`, `Lesson.java`, `CourseFeedback.java`, `OutboxEvent.java`
- `repository/CourseRepository.java` (JPQL search/filter query), `CourseCategoryRepository.java`, `CourseModuleRepository.java`, `LessonRepository.java`, `CourseFeedbackRepository.java`, `OutboxEventRepository.java`
- `service/OutboxService.java` — Publishes `COURSE_CREATED` & `COURSE_PUBLISHED` to `iris.course.events`.
- `controller/CourseController.java` — CRUD, publish/unpublish/archive, owner authorization (`canManage`), module & lesson management, `@Transactional(readOnly = true)` to avoid lazy-init issues.
- `controller/FeedbackController.java` — Student 1–5 star ratings/reviews (updates course average rating) + Admin visibility moderation.
- `security/SecurityConfig.java` — Permits public `GET` catalog/modules/feedback; secures mutations.

#### 3.6 `enrollment-service` (Port `8084` — DB: `iris_enrollment_db`)
- `EnrollmentServiceApplication.java`, `application.yml`, `Dockerfile`, `pom.xml`
- `entity/Enrollment.java` — Tracks student enrollment, lesson/assignment/quiz counts, `overallProgressPct`, `completionEligible`, `status`, timestamps.
- `entity/LessonProgress.java` — Unique `(student_id, course_id, lesson_id)` completion marker.
- `entity/OutboxEvent.java`
- `repository/EnrollmentRepository.java`, `LessonProgressRepository.java` (includes `deleteByStudentIdAndCourseId` for reset), `OutboxEventRepository.java`
- `service/EnrollmentService.java` — Prevents duplicates, syncs assessment counts from `assessment-service`, calculates weighted progress (**50% Lessons + 25% Assignments + 25% Quizzes**), handles **Course Reset**, listens to `iris.assessment.events`, emits `STUDENT_ENROLLED`/`LESSON_COMPLETED`/`COURSE_COMPLETED`, and triggers `POST /api/certificates/generate/{courseId}` automatically when eligible!
- `controller/EnrollmentController.java` — `/api/enrollments`, `/my-courses`, `/course/{id}`, `/course/{id}/reset`, `/check`, `/admin/stats`, `/api/progress/course/{id}`, `/lessons/{lessonId}/complete`.
- `security/SecurityConfig.java`
- `src/test/.../EnrollmentProgressTest.java` — Unit test verifying progress math & strict completion gate.

#### 3.7 `content-service` (Port `8085` — DB: `iris_content_db`)
- `ContentServiceApplication.java`, `application.yml`, `Dockerfile`, `pom.xml`
- `entity/CourseContent.java` — Metadata only (filename, MIME type, size, `storagePath`, ownership — **never stores video blobs in MySQL**).
- `repository/ContentRepository.java`
- `controller/ContentController.java` — Multipart upload (extension allowlist + path-traversal guard), course listing, authenticated download, delete, and **`GET /api/content/stream/{id}`** implementing HTTP **`206 Partial Content` Range streaming**.
- `security/SecurityConfig.java`

#### 3.8 `assessment-service` (Port `8086` — DB: `iris_assessment_db`)
- `AssessmentServiceApplication.java`, `application.yml`, `Dockerfile`, `pom.xml`
- `config/AssessmentSeedRunner.java` — Seeds **5 required assignments** + **11 required quizzes** (60-question Final Exam bank + 10 module quizzes) and upgrades existing rows to `required = true`.
- `entity/Assignment.java`, `AssignmentSubmission.java`, `Quiz.java`, `QuizQuestion.java`, `QuizAttempt.java` (stores `tabSwitchCount` & shuffled `questionMapJson`), `OutboxEvent.java`
- `repository/AssignmentRepository.java`, `AssignmentSubmissionRepository.java`, `QuizRepository.java`, `QuizAttemptRepository.java`, `OutboxEventRepository.java`
- `controller/AssessmentController.java` — Assignment CRUD/submit/grade/authorized download; Quiz CRUD/add-question/list (**strips `correctOption` for students**); **`POST /api/quizzes/{id}/start`** (draws unseen questions first & shuffles A/B/C/D options); `submit` (grades against shuffled map, persists `tabSwitchCount`, publishes `QUIZ_COMPLETED`); `reset-student` endpoint for Course Reset; summary endpoint for `enrollment-service`.
- `security/SecurityConfig.java`

#### 3.9 `certificate-service` (Port `8087` — DB: `iris_certificate_db`)
- `CertificateServiceApplication.java`, `application.yml`, `Dockerfile`, `pom.xml`
- `entity/Certificate.java` — Unique `certificateCode` (`IRIS-YYYY-XXXXXXXX`), student/course/instructor snapshot, score, `issueDate`, `pdfPath`.
- `entity/ProcessedEvent.java`
- `repository/CertificateRepository.java`, `ProcessedRepo.java`
- `service/PdfCertificateGenerator.java` — Uses **OpenPDF** to draw bordered landscape A4 PDF certificates.
- `controller/CertificateController.java` — Kafka listener for `COURSE_COMPLETED`, `POST /generate/{courseId}` (strictly verifies eligibility via `enrollment-service` → `403` if incomplete), `/my-certificates`, owner-only `/{id}/download`, and public `/verify/{certificateCode}`.

#### 3.10 `notification-service` (Port `8088` — DB: `iris_notification_db`)
- `NotificationServiceApplication.java`, `application.yml`, `Dockerfile`, `pom.xml`
- `entity/Notification.java`, `ProcessedEvent.java`
- `repository/NotificationRepo.java`, `ProcessedEventRepo.java`
- `controller/NotificationController.java` — Subscribes to all 5 Kafka topics (10 event types), writes idempotent notifications, exposes `/my-notifications`, `/unread-count`, `/{id}/read`, `/read-all`, and Admin `POST /api/notifications`.

---

## 4. Database Technology & Storage (MySQL 8 — Database-per-Service)

- **Why MySQL 8?** Relational integrity (primary/foreign keys, unique constraints, indexes, transactions), full ACID guarantees, wide industry adoption, and zero licensing cost.
- **Where is it located?**
  - **Docker Mode (active):** Container `iris-mysql`, internal address `mysql:3306`, mapped to host **`localhost:3307`** (to avoid conflicting with Windows `MySQL80` on `3306`). Data persists in Docker volume **`infrastructure_mysql_data`**.
  - **Local Non-Docker Mode (`start-local-demo.ps1`):** H2 file databases stored at `iris-learn/storage/db/iris_*_db.mv.db`.
- **How Spring Boot connects:** Via `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` environment variables in `docker-compose.yml` + `spring.jpa.hibernate.ddl-auto=update`.

### Complete Schema Inventory (`database/schema.sql` & `infrastructure/mysql/init-databases.sql`)
| Database | Tables | Key Columns & Relationships |
|---|---|---|
| **`iris_auth_db`** | `auth_users`, `user_roles`, `refresh_tokens`, `revoked_access_tokens`, `password_reset_tokens`, `outbox_events` | `user_roles.user_id → auth_users.id`; `refresh_tokens.user_id → auth_users.id` (unique `token_hash`, indexed `family_id`); `password_reset_tokens.user_id → auth_users.id`. |
| **`iris_user_db`** | `user_profiles`, `processed_events` | Unique `user_id` & `email`, `role`, `bio`, `headline`, `organization`, `profile_image_path`, `active`. |
| **`iris_course_db`** | `course_categories`, `courses`, `course_modules`, `lessons`, `course_feedback`, `outbox_events` | `course_modules.course_id → courses.id`; `lessons.module_id → course_modules.id` & `course_id → courses.id`; `course_feedback` unique `(course_id, student_id)`. |
| **`iris_enrollment_db`** | `enrollments`, `lesson_progress`, `outbox_events` | Unique `(student_id, course_id)` on `enrollments`; `lesson_progress.enrollment_id → enrollments.id` with unique `(student_id, course_id, lesson_id)`. |
| **`iris_content_db`** | `course_contents` | Stores `course_id`, `module_id`, `lesson_id`, `owner_instructor_id`, `content_type`, `original_filename`, unique `stored_filename`, `storage_path`, `mime_type`, `file_size_bytes`. |
| **`iris_assessment_db`** | `assignments`, `assignment_submissions`, `quizzes`, `quiz_questions`, `quiz_attempts`, `outbox_events` | `assignment_submissions.assignment_id → assignments.id` (unique `(assignment_id, student_id)`); `quiz_questions.quiz_id → quizzes.id`; `quiz_attempts.quiz_id → quizzes.id` (includes `tab_switch_count`, `question_map_json`). |
| **`iris_certificate_db`** | `certificates`, `processed_events` | Unique `certificate_code` & unique `(student_id, course_id)`, `completion_score`, `issue_date`, `pdf_path`. |
| **`iris_notification_db`** | `notifications`, `processed_events` | `user_id`, `event_type`, `title`, `message`, `is_read`, `reference_type`, `reference_id`. |

- **How data survives container restarts:** `docker-compose.yml` mounts named Docker volumes (`mysql_data`, `kafka_data`, `user_profiles`, `content_data`, `assignment_data`, `certificate_data`). Stopping with `docker compose down` keeps every volume intact; **only** `down -v` deletes them.

---

## 5. Complete Supporting Files Inventory
- **Root Config & Env:** `.env` (local secrets, git-ignored), `.env.example` (template), `.gitignore`.
- **Database:** `database/schema.sql`, `database/seed-data.sql`, `database/migrations/V1__initial_schemas.sql`.
- **Infrastructure:** `infrastructure/docker-compose.yml`, `infrastructure/mysql/init-databases.sql`, `infrastructure/kafka/topics.sh`.
- **PowerShell Scripts (`scripts/`):** `setup-project.ps1`, `start-project.ps1` (Docker), `stop-project.ps1` (Docker), `start-local-demo.ps1` (no-Docker H2 demo), `seed-course-media.ps1` (uploads 22 materials), `health-check.ps1`, `run-tests.ps1`.
- **Sample Course (`sample-course/java-programming/`):** `SYLLABUS.md`, `documents/01-Introduction-to-Java.pdf`..`10-Java-Collections.pdf`, `documents/StudentManagementDemo.java`, `assignments/assignment-01-oop-student-cli.md`, `assignments/Assignment-01-OOP-Student-Management-CLI.pdf`, `quizzes/java-fundamentals-quiz.json`, `videos/mod01-introduction-to-java.mp4`..`mod10-java-collections.mp4`, `videos/VIDEO_SCRIPTS_AND_RECORDING_GUIDE.md`.
- **Testing (`testing/`):** `postman/Iris-Learn-LMS.postman_collection.json`, `e2e/playwright.config.js`, `e2e/iris-learn.spec.js`.
- **Screenshots (`docs/screenshots/`):** `01-landing.png` through `11-auto-video-progress.png`.
- **Documentation:** `README.md`, `ARCHITECTURE.md`, `DATABASE_DESIGN.md`, `API_DOCUMENTATION.md`, `INSTALLATION_GUIDE.md`, `USER_MANUAL.md`, `DEVELOPER_GUIDE.md`, `PROJECT_REPORT.md`, `DEMO_SCRIPT.md`, `TESTING_REPORT.md`, `TROUBLESHOOTING.md`.
- **Honest Gap Noted:** `.dockerignore` files are **not currently present** inside `backend/*/` or `frontend/iris-learn-ui/`. Adding `.dockerignore` (`node_modules`, `dist`, `src`, etc.) is a recommended improvement to shrink Docker build contexts.

---

## 6. Docker & Docker Compose Explained Simply
- **Docker Image:** A read-only blueprint containing an app + its runtime (e.g., `eclipse-temurin:21-jre-alpine` + `eureka-server-1.0.0.jar`).
- **Docker Container:** A running, isolated instance of an image (e.g., `iris-auth-service`).
- **Backend `Dockerfile`:** Copies the compiled fat JAR (`target/<service>-1.0.0.jar`) into Alpine Java 21 JRE and launches it with `-Xmx384m` memory cap.
- **Frontend `Dockerfile` + `nginx.conf`:** Stage 1 builds React with Node 22 (`npm run build`); Stage 2 copies `dist/` into Nginx `1.27-alpine`, handles SPA routing (`try_files`), and proxies `/api/`.
- **`docker-compose.yml`:** Starts all services on one private bridge network (`iris-net`) with health checks (`mysql`, `kafka`, `eureka-server`, `api-gateway`) and persistent named volumes.
- **Laptop Resource Impact:** Running 13 containers uses roughly **2.5–4.5 GB RAM** (each Spring Boot container is capped at `-Xmx384m` heap), moderate CPU bursts during startup/builds then low idle CPU, ~2–3 GB disk for images + volumes, and slightly higher battery drain while Docker Desktop's WSL2 VM is active. Run `.\scripts\stop-project.ps1` when finished to free all RAM/CPU immediately.

---

## 7. Admin & Instructor Portals — Complete Explanation
> **Important Distinction in Actual Code:** `ROLE_ADMIN` handles platform governance (users, moderation, statistics, notifications), while `ROLE_INSTRUCTOR` owns course authoring (and Admins also have access to `/instructor/**` routes because endpoints use `@PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")`).

- **Admin Login & Auth:** Initial Admin is bootstrapped by `AdminBootstrapRunner` from `ADMIN_EMAIL` / `ADMIN_PASSWORD` (no public admin signup). Secured by JWT + `hasRole('ADMIN')`.
- **Admin Dashboard (`AdminOverviewPage`):** Calls `/api/users/stats`, `/api/courses/admin/stats`, `/api/enrollments/admin/stats` and renders KPI cards + Recharts **User Role Distribution** pie chart.
- **User Management (`AdminUsersPage`):** Calls `GET /api/users`, `PATCH /api/users/{id}/status`, and `PATCH /api/auth/admin/accounts/{id}/status` to activate/deactivate accounts (deactivating also revokes all refresh tokens!).
- **Course Moderation (`AdminCoursesPage`):** Lists draft/published courses (`includeUnpublished=true`) and lets Admin publish/unpublish any course.
- **Course Authoring (`InstructorPages.jsx`):** Create courses, add modules & lessons, upload `.mp4`/`.pdf`/docs (`POST /api/content/upload`), create assignments, create quizzes & MCQ questions, view enrolled students, and publish courses.
- **Gaps / Recommended Improvements:** Adding a dedicated UI table in `InstructorPages.jsx` for **grading submitted assignment files** (the backend endpoint `PATCH /api/assignments/submissions/{id}/grade` already exists!) and a dedicated **Admin Certificate list page** would further enrich the management UI.

---

## 8. Student Portal — Complete Explanation
- **Registration & Login (`AuthPages.jsx`):** Public registration assigns `ROLE_STUDENT` only (cannot escalate role).
- **Dashboard (`StudentOverviewPage`):** Shows enrolled count, completed count, certificates earned, unread Kafka alerts, Recharts progress bar chart, and Continue Learning cards.
- **Catalog & Enrollment (`CourseCatalogPage`, `CourseDetailPage`):** Search/filter published courses, inspect syllabus/reviews, click **Enroll Now** (`POST /api/enrollments`, duplicate-safe).
- **Learning Studio (`StudentLearningPage`):**
  - **Video Player:** Streams real `.mp4` videos via HTTP `206 Range`; finishing a video (`onEnded`) **auto-completes** its module lesson.
  - **Materials List:** 22 items (10 videos, 10 module PDFs, Assignment 01 PDF, Java sample code) with authenticated Axios blob downloads.
  - **Per-Module Progress Bars:** Shows `Completed` or `0/1 Pending` + direct **`Watch`** buttons.
  - **Reset Course Button:** Confirmation modal calls `POST /api/enrollments/course/{id}/reset` to wipe progress, submissions, and quiz attempts back to `0%`.
  - **Assignments Tab:** 5 required assignments with independent text/file upload forms.
  - **Quizzes Tab:** 11 required quizzes (60-question Final Exam bank + 10 module quizzes), shuffled questions & options per attempt, 15-min countdown timer, **Anti-Tab-Switch Warning Modal (3 strikes = auto-submit)**, and server-side grading.
  - **Automatic Certificate:** Once `10/10` videos + `5/5` assignments + `11/11` quizzes are completed/passed, `EnrollmentService` auto-triggers `CertificateService` to generate the OpenPDF certificate and shows the green **`Download PDF`** banner.
  - **Feedback Tab:** Submit 1–5 star ratings and text reviews.
- **Certificates Page (`StudentCertificatesPage`):** Lists earned certificates with PDF download; anyone can verify any ID publicly at `/verify`.

---

## 9. Student vs. Admin vs. Instructor Comparison
| Feature | Student (`ROLE_STUDENT`) | Instructor (`ROLE_INSTRUCTOR`) | Admin (`ROLE_ADMIN`) |
|---|---|---|---|
| Public Registration | Yes (`/register`) | Controlled invite code (`/register/instructor`) | No (env bootstrap only) |
| Primary Dashboard | `/student` | `/instructor` | `/admin` |
| Browse & Enroll Courses | Yes | View only | View all incl. drafts |
| Watch Videos / Download PDFs | Yes (auto-completes) | Own courses | All courses |
| Submit Assignments / Take Quizzes | Yes (proctored, shuffled) | No | No |
| Earn PDF Certificate | Yes (only at 100% strict) | No | Can download any for audit |
| Create Courses / Modules / Quizzes | **Blocked (`403`)** | Yes (own courses only) | Yes (all courses) |
| Manage Users / Activate / Deactivate | **Blocked (`403`)** | **Blocked (`403`)** | Yes |
| Access `/admin` UI | **Access Denied** | **Access Denied** | Yes |

---

## 10. Complete Step-by-Step Project Workflow
1. **Admin/Instructor logs in** → `POST /api/auth/login` → JWT returned & stored.
2. **Instructor creates course** → `POST /api/courses` → saved in `iris_course_db` → `COURSE_CREATED` event published via outbox.
3. **Instructor adds modules, lessons, uploads videos/PDFs** → metadata saved in `iris_content_db`, files stored in `content_data` Docker volume.
4. **Instructor creates assignments & quizzes, then publishes** → saved in `iris_assessment_db`; `COURSE_PUBLISHED` event emitted.
5. **Student registers & logs in** → `auth-service` hashes password (BCrypt), saves to `iris_auth_db`, publishes `USER_REGISTERED` → Kafka delivers to `user-service` (creates profile) & `notification-service` (welcome alert).
6. **Student browses & enrolls** → `POST /api/enrollments` → saved in `iris_enrollment_db` → Kafka delivers `STUDENT_ENROLLED` notification to student & instructor.
7. **Student watches video to end** → `content-service` streams `206 Partial Content` → `<video onEnded>` triggers `POST /api/progress/.../complete` → lesson marked done, module bar becomes `Completed`, overall progress updates automatically.
8. **Student submits all 5 assignments & passes all 11 quizzes** → `assessment-service` grades shuffled answers, tracks `tabSwitchCount`, publishes `ASSIGNMENT_SUBMITTED` & `QUIZ_COMPLETED`.
9. **System checks strict completion** → `EnrollmentService.recalculate()` verifies `10/10` videos AND `5/5` assignments AND `11/11` passed quizzes.
10. **Automatic certificate generation** → `COURSE_COMPLETED` emitted + REST trigger calls `CertificateService` → OpenPDF writes `IRIS-YYYY-XXXXXXXX.pdf` into `certificate_data` volume.
11. **Student downloads & verifies certificate** → `GET /api/certificates/{id}/download` + public `/verify` page.
12. **Admin monitors platform** → `/admin` displays live counts and Kafka-populated role chart.

---

## 11. REST API & HTTP Methods Explained
- **`GET`** — Read data safely (e.g., `GET /api/courses`, `GET /api/notifications/my-notifications`).
- **`POST`** — Create resources or trigger actions (e.g., `POST /api/auth/login`, `POST /api/enrollments`, `POST /api/quizzes/1/start`).
- **`PUT`** — Replace/update full resource (e.g., `PUT /api/users/me`, `PUT /api/courses/{id}`).
- **`PATCH`** — Partial update (e.g., `PATCH /api/users/{id}/status`, `PATCH /api/notifications/{id}/read`).
- **`DELETE`** — Remove/archive resource (e.g., `DELETE /api/courses/{id}`, `DELETE /api/content/{id}`).

**Example Request → Response Flow (`POST /api/auth/login`):**
```json
// Request
{ "email": "student@irislearn.local", "password": "Student@123!" }

// Response (200 OK)
{
  "accessToken": "eyJhbGciOi...",
  "refreshToken": "xK9p...",
  "tokenType": "Bearer",
  "expiresInSeconds": 3600,
  "user": { "id": 3, "email": "student@irislearn.local", "fullName": "Ananya Verma", "roles": ["ROLE_STUDENT"], "active": true }
}
```

---

## 12. Testing, Debugging & Execution
- **Frontend Tests:** `cd frontend/iris-learn-ui && npm test` (Vitest + RTL — **5/5 passed**).
- **Backend Tests:** `mvn -B test` (JUnit 5 + Mockito — `AuthServiceTest` **3/3**, `EnrollmentProgressTest` **1/1 passed**).
- **API Testing:** Import `testing/postman/Iris-Learn-LMS.postman_collection.json` or open Swagger UI (`:8081–:8088/swagger-ui.html`).
- **E2E Testing:** `testing/e2e/iris-learn.spec.js` (Playwright + Chrome; verified `0` console/page errors live).
- **Checking Logs:** `docker logs -f iris-<service-name>` (e.g., `iris-api-gateway`, `iris-enrollment-service`, `iris-kafka`).
- **Running With Docker:** `.\scripts\start-project.ps1` → `.\scripts\health-check.ps1` → `.\scripts\seed-course-media.ps1` → stop with `.\scripts\stop-project.ps1`.
- **Running Without Docker:** `.\scripts\start-local-demo.ps1` (H2 mode) + `npx vite --host 127.0.0.1 --port 5173`.

---

## 13. Interview Preparation Guide

### 2-Minute Project Pitch
> "I built **Iris Learn**, a full-stack Learning Management System using **React (Vite + Bootstrap 5)** on the frontend and **10 Java 21 Spring Boot microservices** on the backend, orchestrated with **Docker Compose**. Requests enter through **Spring Cloud Gateway** using **Netflix Eureka** for service discovery. Every service owns its own **MySQL 8 database** and communicates asynchronously over **Apache Kafka** using the **transactional outbox pattern** with idempotent consumers. Security uses **BCrypt**, **JWT with refresh-token rotation and revocation**, and strict **RBAC**. Key features include HTTP `206` Range video streaming with **automatic `onEnded` completion tracking**, **5 required assignments**, a **60-question randomized quiz bank with shuffled options and anti-tab-switch proctoring (auto-submit after 3 warnings)**, **course reset**, and **automatic OpenPDF certificate generation** with public verification IDs."

### Top Technical Interview Questions & Answers
1. **Why microservices instead of a monolith?** Independent deployment, isolated database ownership (`iris_*_db`), fault isolation, and scalable media/assessment workloads.
2. **Why store videos on disk instead of MySQL?** Large binary blobs bloat DB memory, backups, and I/O. MySQL holds metadata and ownership; storage holds bytes streamed via HTTP `206` Range requests.
3. **How do you prevent losing Kafka events if the broker is down?** Using the **Transactional Outbox Pattern**: events are saved in `outbox_events` in the same DB transaction as the domain write, and a `@Scheduled` relay publishes them when Kafka is reachable.
4. **How do you prevent duplicate Kafka processing?** Consumers record each `eventId` in `processed_events` inside the same transaction so re-delivered messages are safely ignored (idempotency).
5. **How do you prevent students from cheating on quizzes?** (a) Answer keys (`correctOption`) are stripped from student GET responses, (b) every retake draws unseen questions first and shuffles A/B/C/D options using a server-stored `questionMapJson`, and (c) the UI monitors `visibilitychange`/`blur` and auto-submits after 3 tab switches.
6. **How do you secure JWT logout and refresh tokens?** Access token `jti` values are added to `revoked_access_tokens` on logout. Refresh tokens are opaque, SHA-256 hashed, rotated on every refresh, and sharing a `familyId` lets reuse detection revoke the entire token family.
7. **Why do you validate JWT in both Gateway and microservices?** **Defense in depth**: even if someone bypasses the gateway internally, every microservice still enforces authentication, `@PreAuthorize` roles, and resource ownership checks.
8. **How do Docker containers keep MySQL data after restarting?** Named Docker volumes (`mysql_data`, `content_data`, `certificate_data`) live outside the container lifecycle, so `docker compose down` preserves all data.
