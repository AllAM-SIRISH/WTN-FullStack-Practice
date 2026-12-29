# Iris Campus – Student Management Backend Mini Project (Day 10)

## Included
- Maven multi-module project: Eureka, Student, Course, Marks, API Gateway
- Student/Course/Marks REST APIs and MySQL persistence
- Kafka `student-events` producer and consumer
- OpenFeign Student lookup from Marks Service
- Resilience4J Circuit Breaker around Course Service
- Springdoc Swagger/OpenAPI docs
- JUnit 5 and Mockito sample tests
- Postman collection, SQL database notes, architecture diagram, lab report

## Requirements
JDK 17, Maven 3.9+, MySQL 8, Docker Desktop, Postman.

## Configure MySQL
Set environment variables before starting:
- `DB_USER` (default root)
- `DB_PASSWORD` (default root; replace with your local password)

Databases are configured to auto-create: `iris_student`, `iris_course`, `iris_marks`.
Review `database/schema.sql`.

## Start Kafka
From root:
```bash
docker compose up -d
```
Kafka runs at `localhost:9092`; Kafka UI at `localhost:8090`. Topic auto-creation is enabled;
the producer uses `student-events`.

## Run in order
Run each module in a separate terminal:
```bash
cd eureka-server && mvn spring-boot:run
cd student-service && mvn spring-boot:run
cd course-service && mvn spring-boot:run
cd marks-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```
Or build all modules from root using `mvn clean package`.

## URLs
- Eureka: http://localhost:8761
- Gateway: http://localhost:8080
- Student Swagger: http://localhost:8081/swagger-ui.html
- Course Swagger: http://localhost:8082/swagger-ui.html
- Marks Swagger: http://localhost:8083/swagger-ui.html
- Kafka UI: http://localhost:8090

## API examples
Student: `POST /api/students`, `GET /api/students`, `GET /api/students/{id}`, `PUT /api/students/{id}`, `DELETE /api/students/{id}`
Course: `POST /api/courses`, `GET /api/courses`, `GET /api/courses/{id}`, `DELETE /api/courses/{id}`
Marks: `POST /api/marks`, `GET /api/marks`, `GET /api/marks/student/{id}`, `GET /api/marks/course-check`

Import `postman/Iris-Campus-Day10.postman_collection.json`.

## Tests
From project root: `mvn test`. If you want to test one module: `mvn -pl student-service test`.

## Notes
This archive is a prepared starter mini-project, not a production-hardened system. Cross-service IDs are stored without distributed transactions; add authentication, DTOs, centralized error handling, migrations, and service-level integration tests for production. Maven build and runtime are not verified in this generation environment.
