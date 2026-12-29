# Iris Learn — REST API & Kafka Event Documentation

All frontend requests enter through the **API Gateway** (`http://localhost:8080`). Internal service ports (`8081–8088`) also expose Swagger UI at `/swagger-ui.html`.

## REST Endpoints

### Auth Service (`/api/auth`)
- `POST /api/auth/register/student` — Public student registration
- `POST /api/auth/register/instructor` — Controlled instructor registration (`instructorCode`)
- `POST /api/auth/login` — Authenticate -> `{ accessToken, refreshToken, user }`
- `POST /api/auth/refresh` — Rotate refresh token (reuse revokes token family)
- `POST /api/auth/logout` — Revoke access token `jti` and refresh token
- `POST /api/auth/forgot-password` / `POST /api/auth/reset-password` — Local demo reset flow
- `GET /api/auth/validate` — Validate bearer JWT
- `GET /api/auth/admin/accounts` & `PATCH /api/auth/admin/accounts/{id}/status` — Admin only

### User Service (`/api/users`)
- `GET /api/users/me` / `PUT /api/users/me` / `POST /api/users/me/avatar`
- `GET /api/users` / `PATCH /api/users/{userId}/status` / `PATCH /api/users/{userId}/role` / `GET /api/users/stats` (Admin)

### Course & Feedback Service (`/api/courses`, `/api/feedback`)
- `GET /api/courses?q=&category=&level=&page=&size=` — Browse published courses
- `GET /api/courses/categories` — List categories
- `GET /api/courses/my-courses` — Instructor's own courses
- `GET /api/courses/{id}` / `GET /api/courses/{id}/modules`
- `POST /api/courses` / `PUT /api/courses/{id}` / `DELETE /api/courses/{id}`
- `POST /api/courses/{id}/publish` / `POST /api/courses/{id}/unpublish`
- `POST /api/courses/{id}/modules` / `POST /api/courses/{id}/modules/{moduleId}/lessons`
- `POST /api/feedback` (Student) / `GET /api/feedback/course/{courseId}` / `PATCH /api/feedback/{id}/visibility` (Admin)

### Enrollment & Progress Service (`/api/enrollments`, `/api/progress`)
- `POST /api/enrollments` — Enroll in published course (prevents duplicates)
- `GET /api/enrollments/my-courses` / `GET /api/enrollments/course/{courseId}` (Instructor/Admin)
- `POST /api/progress/course/{courseId}/lessons/{lessonId}/complete`
- `GET /api/progress/course/{courseId}`

### Content Service (`/api/content`)
- `POST /api/content/upload` (multipart) — Instructor/Admin upload video/PDF/document
- `GET /api/content/course/{courseId}` — List materials
- `GET /api/content/stream/{id}` — Video streaming with HTTP `Range` (`206 Partial Content`)
- `GET /api/content/download/{id}` — File download

### Assessment Service (`/api/assignments`, `/api/quizzes`)
- `POST /api/assignments` / `GET /api/assignments/course/{courseId}`
- `POST /api/assignments/{id}/submit` (multipart) / `GET /api/assignments/{id}/submissions`
- `PATCH /api/assignments/submissions/{submissionId}/grade`
- `POST /api/quizzes` / `POST /api/quizzes/{id}/questions`
- `GET /api/quizzes/course/{courseId}` (strips `correctOption` for students!)
- `POST /api/quizzes/{id}/submit` — Auto-grades MCQ answers & publishes `QUIZ_COMPLETED`

### Certificate Service (`/api/certificates`)
- `POST /api/certificates/generate/{courseId}` — Verifies eligibility via EnrollmentService & generates PDF
- `GET /api/certificates/my-certificates`
- `GET /api/certificates/{id}/download` — Owner or Admin only
- `GET /api/certificates/verify/{certificateCode}` — Public verification

### Notification Service (`/api/notifications`)
- `GET /api/notifications/my-notifications` / `GET /api/notifications/unread-count`
- `PATCH /api/notifications/{id}/read` / `POST /api/notifications/read-all`
- `POST /api/notifications` (Admin)

## Kafka Event Contracts
| Topic | Events |
|---|---|
| `iris.user.events` | `USER_REGISTERED`, `INSTRUCTOR_REGISTERED` |
| `iris.course.events` | `COURSE_CREATED`, `COURSE_PUBLISHED` |
| `iris.enrollment.events` | `STUDENT_ENROLLED`, `LESSON_COMPLETED`, `COURSE_COMPLETED` |
| `iris.assessment.events` | `ASSIGNMENT_SUBMITTED`, `QUIZ_COMPLETED` |
| `iris.certificate.events` | `CERTIFICATE_GENERATED` |

A Postman-compatible collection is provided at [testing/postman/Iris-Learn-LMS.postman_collection.json](testing/postman/Iris-Learn-LMS.postman_collection.json).
