# Iris Learn — User Manual

## 1. Administrator Workflow
1. Log in at `/login` with the configured `ADMIN_EMAIL` and `ADMIN_PASSWORD`.
2. Open **Platform Overview** (`/admin`) to inspect user counts, published courses, enrollments, and role distribution chart.
3. Navigate to **User Management** (`/admin/users`) to activate or deactivate accounts.
4. Open **Course Moderation** (`/admin/courses`) to publish or unpublish courses across instructors.

## 2. Instructor Workflow
1. Register at `/register/instructor` using the invite code (`IRIS-INSTRUCTOR-2026` by default in dev) or log in as `instructor@irislearn.local`.
2. From **Instructor Dashboard** (`/instructor`), click **New Course**.
3. Enter title (*Java Programming Fundamentals*), description, objectives, category, level, duration, and pass percentage.
4. Open **Manage** (Course Builder):
   - Add modules and lessons.
   - Upload real `.mp4`/`.webm` videos and `.pdf` notes.
   - Create assignments with max marks.
   - Create quizzes and add multiple-choice questions with correct options.
   - Click **Publish Course**.

## 3. Student Workflow
1. Register publicly at `/register` or log in as `student@irislearn.local`.
2. Browse **Courses** (`/courses`), filter by category/level, and open **Java Programming Fundamentals**.
3. Click **Enroll Now** to open the **Learning Studio**.
4. Watch uploaded video lessons, download PDFs, and click **Complete** on each lesson.
5. Open the **Assignments** tab to submit your solution text/file.
6. Open the **Quizzes** tab to start the timed MCQ quiz and view your instant score.
7. Once progress reaches 100%, click **Claim Certificate** (or visit `/student/certificates`) to download your verified PDF certificate.
8. Verify any certificate publicly at `/verify` using its unique Certificate ID.
9. Submit a 1–5 star rating and review in the **Feedback & Rating** tab.
