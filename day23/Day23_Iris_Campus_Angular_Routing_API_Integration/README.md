# Iris Campus — Day 23: Angular Routing & API Integration

Full-stack Angular + Spring Boot + MySQL lab project.

## Covered
- Routes: `/home`, `/students`, `/students/:id`, `/add-student`
- RouterLink, RouterOutlet and dynamic student profile routing
- Fetch records from MySQL using Spring Boot REST API and Angular HttpClient
- Loading, API error, empty list and retry states
- Add student form submits to backend

## Requirements
Node.js/npm, Java 17+, Maven, MySQL 8+.

## Database
Create database in MySQL:
```sql
CREATE DATABASE iris_campus;
```
Set your MySQL password in `spring-backend/src/main/resources/application.properties`.

## Start backend
```bash
cd spring-backend
mvn spring-boot:run
```
API: `http://localhost:8080/api/students`

## Start Angular in another terminal
```bash
cd angular
npm install
npm start
```
Open `http://localhost:4200`.

Backend seeds three sample students if the table is empty. CORS is configured for localhost:4200.

**Testing note:** This ZIP has not been verified through npm install, Maven build, or browser/API testing in this environment.
