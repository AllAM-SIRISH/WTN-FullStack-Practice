# Installation Guide — Iris Learn LMS

## Prerequisites
- **Option A (Recommended):** Docker Desktop + Node.js LTS (v20/v22)
- **Option B (Manual Local):** Java 21, Apache Maven 3.9+, MySQL 8, Apache Kafka 3.8+, Node.js LTS (v20/v22)

## Option A: Run Everything with Docker Compose
1. Clone/extract `iris-learn`.
2. Copy `.env.example` to `.env` and set strong local values for `JWT_SECRET` (64+ chars), `MYSQL_ROOT_PASSWORD`, and `ADMIN_PASSWORD`.
3. Run:
   ```powershell
   .\scripts\setup-project.ps1
   .\scripts\start-project.ps1
   ```
4. Wait ~45–60 seconds, then verify health:
   ```powershell
   .\scripts\health-check.ps1
   ```
5. Open http://localhost:5173

## Option B: Run Manually Without Docker
1. Start **MySQL 8** and execute `infrastructure/mysql/init-databases.sql` (and optionally `database/schema.sql`).
2. Start **Apache Kafka 3.8+** in KRaft mode on `localhost:9092`.
3. Export environment variables from `.env`.
4. Build backend reactor:
   ```powershell
   cd backend
   mvn -DskipTests clean package
   ```
5. Start services in order:
   1. `eureka-server` (`8761`)
   2. `api-gateway` (`8080`)
   3. `auth-service` (`8081`), `user-service` (`8082`), `course-service` (`8083`), `enrollment-service` (`8084`), `content-service` (`8085`), `assessment-service` (`8086`), `certificate-service` (`8087`), `notification-service` (`8088`)
6. Start frontend:
   ```powershell
   cd frontend/iris-learn-ui
   npm install
   npm run dev
   ```
