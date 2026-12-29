# Iris Campus – Student Management Dashboard
## Day 25: Final Angular Evaluation & Full-Stack Project

A final evaluation-ready student management dashboard with Angular frontend, Spring Boot REST API backend, and MySQL database.

### Included
- Dashboard summary cards and responsive student management UI
- Complete CRUD: register, list, view, update, delete students
- Angular routing, HttpClient API integration, template-driven and reactive form patterns
- Loading, empty, validation, and API error states
- Spring Boot REST API with Spring Data JPA and MySQL
- Demo data seed on first startup
- API documentation/demo requests in `docs/API_DEMO.md`
- GitHub publishing checklist in `docs/GITHUB_SUBMISSION.md`
- Screenshot checklist in `docs/SCREENSHOTS.md`

> Source project generated as a learning scaffold. Maven/npm builds and browser/database execution have not been verified in this environment. Follow setup steps and resolve any dependency/version issues shown locally.

## Requirements
- Java 17+
- Maven 3.8+
- Node.js 18+ and npm
- MySQL 8+

## 1. Configure MySQL
Create the database:
```sql
CREATE DATABASE iris_campus;
```
Update `spring-backend/src/main/resources/application.properties` with your MySQL username/password.

## 2. Start Spring Boot backend
```bash
cd spring-backend
mvn spring-boot:run
```
API base URL: `http://localhost:8080/api/students`

## 3. Start Angular frontend
Open another terminal:
```bash
cd angular
npm install
npm start
```
Open `http://localhost:4200`.

## 4. CRUD evaluation flow
1. Register a student from **Add Student**.
2. Confirm the record appears in the student table and dashboard count.
3. Open **View** to see profile details.
4. Use **Edit** to update the record and confirm changes persist after refresh.
5. Use **Delete**, confirm the prompt, and verify the record disappears.
6. Restart backend or refresh frontend to demonstrate persistence through MySQL.

## Project structure
- `angular/` – Angular application
- `spring-backend/` – Spring Boot REST API and JPA persistence
- `docs/` – API demo, GitHub checklist, screenshots checklist

## GitHub publishing
See `docs/GITHUB_SUBMISSION.md`. Do not commit database passwords or personal information.
