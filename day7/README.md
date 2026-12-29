# Day 07 – Iris Campus: Introduction to Microservices

Educational Wipro TalentNext lab project demonstrating a Student Management application first as a monolith, then as three independent microservices.

## Technology
- Java 17
- Spring Boot 3.4.5
- Maven
- Spring Web
- In-memory sample data (no database needed)
- Postman / curl for API testing

## Project structure
```text
Day07_Iris_Campus_Introduction_to_Microservices/
├── monolith-student-management/     # Student, Course, Marks, Department modules in one app
├── student-service/                 # Independent Student service, port 8081
├── course-service/                  # Independent Course service, port 8082
├── marks-service/                   # Independent Marks service, port 8083
├── postman/Day07-Microservices.postman_collection.json
├── docs/architecture.md
├── docs/module-dependencies.md
└── docs/lab-report.md
```

## Requirements
- JDK 17+
- Maven 3.8+
- Postman (optional; curl commands are also supplied)

## Run the monolithic app
Open a terminal in `monolith-student-management`:
```bash
mvn spring-boot:run
```
Base URL: `http://localhost:8080`

Try:
- `GET http://localhost:8080/api/students`
- `GET http://localhost:8080/api/courses`
- `GET http://localhost:8080/api/marks`
- `GET http://localhost:8080/api/departments`
- `GET http://localhost:8080/api/departments/1/students`

## Run microservices independently
Open three separate terminals and run:

Terminal 1:
```bash
cd student-service
mvn spring-boot:run
```
Student service: `http://localhost:8081`

Terminal 2:
```bash
cd course-service
mvn spring-boot:run
```
Course service: `http://localhost:8082`

Terminal 3:
```bash
cd marks-service
mvn spring-boot:run
```
Marks service: `http://localhost:8083`

Endpoints:
- Student: `GET /api/students`, `GET /api/students/{id}`
- Course: `GET /api/courses`, `GET /api/courses/{id}`
- Marks: `GET /api/marks`, `GET /api/marks/student/{studentId}`

## Postman
Import `postman/Day07-Microservices.postman_collection.json` into Postman. Run the monolith requests or the independent microservice requests after starting the relevant app.

## Notes
- This is a focused introductory lab, not a production system.
- Data is stored in memory and resets when the application restarts.
- The microservices are independently runnable and expose their own REST APIs.
- The lab demonstrates splitting modules; it does not yet implement service-to-service HTTP calls, API Gateway, service discovery, distributed persistence, authentication, or Docker.
