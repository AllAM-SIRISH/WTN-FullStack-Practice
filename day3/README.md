# Day 03 – JPA Advanced Operations | Iris Campus
Spring Boot 3.4.5, Java 17, Spring Data JPA, MySQL.

## Features
- Pagination and dynamic sorting with PageRequest/Sort
- Sort by student name (ascending) and marks (descending)
- Paginated department filtering
- One-to-One Student–Address
- One-to-Many Department–Students (Student side uses Many-to-One)
- Many-to-Many Students–Courses using `student_courses`
- JPQL for minimum marks, department name and course enrollment

## Run
1. Install Java 17+, Maven and MySQL 8.
2. Run `CREATE DATABASE studentdb;`
3. Change password in `src/main/resources/application.properties` from `CHANGE_ME_TO_YOUR_MYSQL_PASSWORD`.
4. Run `mvn spring-boot:run` from project root.
5. Hibernate creates/updates mapped tables.

## Endpoints
- POST `/api/departments` body `{"name":"Computer Science"}`
- POST `/api/courses` body `{"title":"Java","courseCode":"JAVA101"}`
- POST `/api/students` body:
`{"studentName":"Ananya Rao","rollNumber":"KL001","departmentName":"CSE","marks":91.5,"address":{"street":"Main Road","city":"Vijayawada","state":"Andhra Pradesh","postalCode":"520001"}}`
- GET `/api/students?page=0&size=5&sortBy=studentName&direction=asc`
- GET `/api/students?page=0&size=5&sortBy=marks&direction=desc`
- GET `/api/students/department/CSE?page=0&size=5`
- GET `/api/students/sorted/name`
- GET `/api/students/sorted/marks`
- GET `/api/students/jpql/min-marks/80`
- GET `/api/students/jpql/department/Computer%20Science`
- GET `/api/students/jpql/course/JAVA101`

## Relationship example
Create department/course first, then use their existing IDs in student JSON:
`{"studentName":"Ravi Kumar","rollNumber":"KL002","departmentName":"CSE","marks":84,"department":{"id":1},"courses":[{"id":1},{"id":2}],"address":{"street":"MG Road","city":"Guntur","state":"Andhra Pradesh","postalCode":"522001"}}`
For production, use DTOs and service-layer lookups rather than accepting entity graphs directly.

## Verify MySQL
`USE studentdb; SHOW TABLES; SELECT * FROM students; SELECT * FROM department; SELECT * FROM course; SELECT * FROM student_courses;`

## Screenshot note
`screenshots-preview/` contains illustrative expected-output previews only, not live Postman/MySQL screenshots. Capture actual output locally before submission.
