-- =============================================================================
-- Iris Learn LMS - Consolidated Reference Database Schema (MySQL 8)
-- Each microservice OWNS its own database schema exclusively.
-- No microservice directly queries another microservice's schema.
-- =============================================================================

-- ======================== 1. AUTH SERVICE (iris_auth_db) =====================
CREATE DATABASE IF NOT EXISTS iris_auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iris_auth_db;

CREATE TABLE IF NOT EXISTS auth_users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    email           VARCHAR(180) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(150) NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_auth_users_email (email),
    INDEX idx_auth_users_active (active)
);

CREATE TABLE IF NOT EXISTS user_roles (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    role_name       VARCHAR(40) NOT NULL,
    CONSTRAINT uk_user_role UNIQUE (user_id, role_name),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES auth_users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    token_hash      VARCHAR(128) NOT NULL UNIQUE,
    family_id       VARCHAR(64) NOT NULL,
    expires_at      TIMESTAMP NOT NULL,
    revoked         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_refresh_user (user_id),
    INDEX idx_refresh_family (family_id),
    CONSTRAINT fk_refresh_user FOREIGN KEY (user_id) REFERENCES auth_users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS revoked_access_tokens (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    jti             VARCHAR(100) NOT NULL UNIQUE,
    expires_at      TIMESTAMP NOT NULL,
    revoked_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    token_hash      VARCHAR(128) NOT NULL UNIQUE,
    expires_at      TIMESTAMP NOT NULL,
    used            BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reset_user FOREIGN KEY (user_id) REFERENCES auth_users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS outbox_events (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id        VARCHAR(64) NOT NULL UNIQUE,
    topic           VARCHAR(120) NOT NULL,
    event_type      VARCHAR(80) NOT NULL,
    aggregate_key   VARCHAR(100) NOT NULL,
    payload_json    JSON NOT NULL,
    published       BOOLEAN NOT NULL DEFAULT FALSE,
    retry_count     INT NOT NULL DEFAULT 0,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at    TIMESTAMP NULL,
    INDEX idx_auth_outbox_pub (published, created_at)
);

-- ======================== 2. USER SERVICE (iris_user_db) =====================
CREATE DATABASE IF NOT EXISTS iris_user_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iris_user_db;

CREATE TABLE IF NOT EXISTS user_profiles (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE,
    email               VARCHAR(180) NOT NULL UNIQUE,
    full_name           VARCHAR(150) NOT NULL,
    role                VARCHAR(40) NOT NULL,
    bio                 TEXT NULL,
    headline            VARCHAR(200) NULL,
    phone               VARCHAR(30) NULL,
    organization        VARCHAR(150) NULL,
    profile_image_path  VARCHAR(500) NULL,
    active              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_profiles_role (role),
    INDEX idx_profiles_active (active)
);

CREATE TABLE IF NOT EXISTS processed_events (
    event_id        VARCHAR(64) PRIMARY KEY,
    event_type      VARCHAR(80) NOT NULL,
    processed_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ======================== 3. COURSE SERVICE (iris_course_db) =================
CREATE DATABASE IF NOT EXISTS iris_course_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iris_course_db;

CREATE TABLE IF NOT EXISTS course_categories (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    slug            VARCHAR(120) NOT NULL UNIQUE,
    description     VARCHAR(300) NULL
);

CREATE TABLE IF NOT EXISTS courses (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    title               VARCHAR(200) NOT NULL,
    slug                VARCHAR(220) NOT NULL UNIQUE,
    subtitle            VARCHAR(300) NULL,
    description         TEXT NOT NULL,
    learning_objectives TEXT NULL,
    category            VARCHAR(100) NOT NULL,
    level               VARCHAR(40) NOT NULL,
    duration_hours      INT NOT NULL DEFAULT 1,
    thumbnail_url       VARCHAR(500) NULL,
    instructor_id       BIGINT NOT NULL,
    instructor_name     VARCHAR(150) NOT NULL,
    status              VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    is_free             BOOLEAN NOT NULL DEFAULT TRUE,
    price               DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    passing_percentage  INT NOT NULL DEFAULT 60,
    average_rating      DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    rating_count        INT NOT NULL DEFAULT 0,
    published_at        TIMESTAMP NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_courses_status (status),
    INDEX idx_courses_category (category),
    INDEX idx_courses_level (level),
    INDEX idx_courses_instructor (instructor_id)
);

CREATE TABLE IF NOT EXISTS course_modules (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id       BIGINT NOT NULL,
    title           VARCHAR(200) NOT NULL,
    description     TEXT NULL,
    order_index     INT NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_modules_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    INDEX idx_modules_course_order (course_id, order_index)
);

CREATE TABLE IF NOT EXISTS lessons (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id       BIGINT NOT NULL,
    module_id       BIGINT NOT NULL,
    title           VARCHAR(200) NOT NULL,
    description     TEXT NULL,
    lesson_type     VARCHAR(30) NOT NULL DEFAULT 'VIDEO',
    duration_mins   INT NOT NULL DEFAULT 10,
    order_index     INT NOT NULL,
    mandatory       BOOLEAN NOT NULL DEFAULT TRUE,
    content_id      BIGINT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lessons_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT fk_lessons_module FOREIGN KEY (module_id) REFERENCES course_modules(id) ON DELETE CASCADE,
    INDEX idx_lessons_course (course_id),
    INDEX idx_lessons_module_order (module_id, order_index)
);

CREATE TABLE IF NOT EXISTS course_feedback (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id       BIGINT NOT NULL,
    student_id      BIGINT NOT NULL,
    student_name    VARCHAR(150) NOT NULL,
    rating          INT NOT NULL,
    review_text     TEXT NULL,
    hidden          BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_feedback_course_student UNIQUE (course_id, student_id),
    CONSTRAINT fk_feedback_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    INDEX idx_feedback_course (course_id)
);

CREATE TABLE IF NOT EXISTS outbox_events (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id        VARCHAR(64) NOT NULL UNIQUE,
    topic           VARCHAR(120) NOT NULL,
    event_type      VARCHAR(80) NOT NULL,
    aggregate_key   VARCHAR(100) NOT NULL,
    payload_json    JSON NOT NULL,
    published       BOOLEAN NOT NULL DEFAULT FALSE,
    retry_count     INT NOT NULL DEFAULT 0,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at    TIMESTAMP NULL,
    INDEX idx_course_outbox_pub (published, created_at)
);

-- ======================== 4. ENROLLMENT SERVICE (iris_enrollment_db) =========
CREATE DATABASE IF NOT EXISTS iris_enrollment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iris_enrollment_db;

CREATE TABLE IF NOT EXISTS enrollments (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id              BIGINT NOT NULL,
    student_name            VARCHAR(150) NOT NULL,
    student_email           VARCHAR(180) NOT NULL,
    course_id               BIGINT NOT NULL,
    course_title            VARCHAR(200) NOT NULL,
    instructor_id           BIGINT NOT NULL,
    instructor_name         VARCHAR(150) NOT NULL,
    status                  VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    total_lessons           INT NOT NULL DEFAULT 0,
    completed_lessons_count INT NOT NULL DEFAULT 0,
    lesson_progress_pct     DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    assignments_completed   INT NOT NULL DEFAULT 0,
    total_assignments       INT NOT NULL DEFAULT 0,
    quizzes_passed          INT NOT NULL DEFAULT 0,
    total_quizzes           INT NOT NULL DEFAULT 0,
    overall_progress_pct    DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    completion_eligible     BOOLEAN NOT NULL DEFAULT FALSE,
    enrolled_at             TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at            TIMESTAMP NULL,
    CONSTRAINT uk_enrollment_student_course UNIQUE (student_id, course_id),
    INDEX idx_enroll_student (student_id),
    INDEX idx_enroll_course (course_id),
    INDEX idx_enroll_status (status)
);

CREATE TABLE IF NOT EXISTS lesson_progress (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id   BIGINT NOT NULL,
    student_id      BIGINT NOT NULL,
    course_id       BIGINT NOT NULL,
    lesson_id       BIGINT NOT NULL,
    completed       BOOLEAN NOT NULL DEFAULT TRUE,
    completed_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_lesson_prog UNIQUE (student_id, course_id, lesson_id),
    CONSTRAINT fk_lp_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollments(id) ON DELETE CASCADE,
    INDEX idx_lp_course_student (course_id, student_id)
);

CREATE TABLE IF NOT EXISTS outbox_events (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id        VARCHAR(64) NOT NULL UNIQUE,
    topic           VARCHAR(120) NOT NULL,
    event_type      VARCHAR(80) NOT NULL,
    aggregate_key   VARCHAR(100) NOT NULL,
    payload_json    JSON NOT NULL,
    published       BOOLEAN NOT NULL DEFAULT FALSE,
    retry_count     INT NOT NULL DEFAULT 0,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at    TIMESTAMP NULL,
    INDEX idx_enroll_outbox_pub (published, created_at)
);

-- ======================== 5. CONTENT SERVICE (iris_content_db) ===============
CREATE DATABASE IF NOT EXISTS iris_content_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iris_content_db;

CREATE TABLE IF NOT EXISTS course_contents (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id           BIGINT NOT NULL,
    module_id           BIGINT NULL,
    lesson_id           BIGINT NULL,
    owner_instructor_id BIGINT NOT NULL,
    title               VARCHAR(200) NOT NULL,
    description         TEXT NULL,
    content_type        VARCHAR(30) NOT NULL,
    original_filename   VARCHAR(255) NOT NULL,
    stored_filename     VARCHAR(255) NOT NULL UNIQUE,
    storage_path        VARCHAR(600) NOT NULL,
    mime_type           VARCHAR(120) NOT NULL,
    file_size_bytes     BIGINT NOT NULL,
    order_index         INT NOT NULL DEFAULT 1,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_content_course (course_id),
    INDEX idx_content_module (module_id),
    INDEX idx_content_lesson (lesson_id)
);

-- ======================== 6. ASSESSMENT SERVICE (iris_assessment_db) =========
CREATE DATABASE IF NOT EXISTS iris_assessment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iris_assessment_db;

CREATE TABLE IF NOT EXISTS assignments (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id           BIGINT NOT NULL,
    instructor_id       BIGINT NOT NULL,
    title               VARCHAR(200) NOT NULL,
    description         TEXT NOT NULL,
    instructions_file   VARCHAR(500) NULL,
    deadline            TIMESTAMP NULL,
    max_marks           INT NOT NULL DEFAULT 100,
    allowed_file_types  VARCHAR(150) NOT NULL DEFAULT 'pdf,doc,docx,zip,java,txt',
    required            BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_assign_course (course_id)
);

CREATE TABLE IF NOT EXISTS assignment_submissions (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    assignment_id       BIGINT NOT NULL,
    course_id           BIGINT NOT NULL,
    student_id          BIGINT NOT NULL,
    student_name        VARCHAR(150) NOT NULL,
    submission_text     TEXT NULL,
    original_filename   VARCHAR(255) NULL,
    stored_filename     VARCHAR(255) NULL,
    storage_path        VARCHAR(600) NULL,
    submitted_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    late_submission     BOOLEAN NOT NULL DEFAULT FALSE,
    status              VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    marks_awarded       INT NULL,
    instructor_feedback TEXT NULL,
    reviewed_at         TIMESTAMP NULL,
    CONSTRAINT uk_assign_sub UNIQUE (assignment_id, student_id),
    CONSTRAINT fk_sub_assignment FOREIGN KEY (assignment_id) REFERENCES assignments(id) ON DELETE CASCADE,
    INDEX idx_sub_course_student (course_id, student_id)
);

CREATE TABLE IF NOT EXISTS quizzes (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id           BIGINT NOT NULL,
    instructor_id       BIGINT NOT NULL,
    title               VARCHAR(200) NOT NULL,
    description         TEXT NULL,
    duration_minutes    INT NOT NULL DEFAULT 15,
    passing_percentage  INT NOT NULL DEFAULT 60,
    required            BOOLEAN NOT NULL DEFAULT TRUE,
    published           BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_quiz_course (course_id)
);

CREATE TABLE IF NOT EXISTS quiz_questions (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    quiz_id             BIGINT NOT NULL,
    question_text       TEXT NOT NULL,
    option_a            VARCHAR(400) NOT NULL,
    option_b            VARCHAR(400) NOT NULL,
    option_c            VARCHAR(400) NOT NULL,
    option_d            VARCHAR(400) NOT NULL,
    correct_option      CHAR(1) NOT NULL,
    marks               INT NOT NULL DEFAULT 1,
    order_index         INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_question_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE,
    INDEX idx_qq_quiz (quiz_id)
);

CREATE TABLE IF NOT EXISTS quiz_attempts (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    quiz_id             BIGINT NOT NULL,
    course_id           BIGINT NOT NULL,
    student_id          BIGINT NOT NULL,
    student_name        VARCHAR(150) NOT NULL,
    started_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at        TIMESTAMP NULL,
    score_marks         INT NOT NULL DEFAULT 0,
    total_marks         INT NOT NULL DEFAULT 0,
    percentage          DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    passed              BOOLEAN NOT NULL DEFAULT FALSE,
    status              VARCHAR(30) NOT NULL DEFAULT 'IN_PROGRESS',
    answers_json        JSON NULL,
    CONSTRAINT fk_attempt_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE,
    INDEX idx_attempt_quiz_student (quiz_id, student_id),
    INDEX idx_attempt_course_student (course_id, student_id)
);

CREATE TABLE IF NOT EXISTS outbox_events (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id        VARCHAR(64) NOT NULL UNIQUE,
    topic           VARCHAR(120) NOT NULL,
    event_type      VARCHAR(80) NOT NULL,
    aggregate_key   VARCHAR(100) NOT NULL,
    payload_json    JSON NOT NULL,
    published       BOOLEAN NOT NULL DEFAULT FALSE,
    retry_count     INT NOT NULL DEFAULT 0,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at    TIMESTAMP NULL,
    INDEX idx_assess_outbox_pub (published, created_at)
);

-- ======================== 7. CERTIFICATE SERVICE (iris_certificate_db) =======
CREATE DATABASE IF NOT EXISTS iris_certificate_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iris_certificate_db;

CREATE TABLE IF NOT EXISTS certificates (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    certificate_code    VARCHAR(64) NOT NULL UNIQUE,
    student_id          BIGINT NOT NULL,
    student_name        VARCHAR(150) NOT NULL,
    course_id           BIGINT NOT NULL,
    course_title        VARCHAR(200) NOT NULL,
    instructor_name     VARCHAR(150) NOT NULL,
    completion_score    DECIMAL(5,2) NOT NULL,
    issue_date          DATE NOT NULL,
    pdf_path            VARCHAR(600) NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_cert_student_course UNIQUE (student_id, course_id),
    INDEX idx_cert_code (certificate_code),
    INDEX idx_cert_student (student_id)
);

CREATE TABLE IF NOT EXISTS processed_events (
    event_id        VARCHAR(64) PRIMARY KEY,
    event_type      VARCHAR(80) NOT NULL,
    processed_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ======================== 8. NOTIFICATION SERVICE (iris_notification_db) =====
CREATE DATABASE IF NOT EXISTS iris_notification_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iris_notification_db;

CREATE TABLE IF NOT EXISTS notifications (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    event_type      VARCHAR(80) NOT NULL,
    title           VARCHAR(200) NOT NULL,
    message         TEXT NOT NULL,
    is_read         BOOLEAN NOT NULL DEFAULT FALSE,
    reference_type  VARCHAR(60) NULL,
    reference_id    VARCHAR(100) NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_notif_user_read (user_id, is_read),
    INDEX idx_notif_created (created_at)
);

CREATE TABLE IF NOT EXISTS processed_events (
    event_id        VARCHAR(64) PRIMARY KEY,
    event_type      VARCHAR(80) NOT NULL,
    processed_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
