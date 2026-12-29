# Iris Campus — Day 02 Spring Data JPA & MySQL

## What this lab implements
- `studentdb` MySQL database setup
- Spring Boot datasource configuration
- JPA `Student` entity mapped to `students` table
- `StudentRepository extends JpaRepository<Student, Long>`
- CRUD repository operations: `save`, `findAll`, `findById`, `deleteById`
- Derived query methods: `findByDepartment`, `findByStudentName`, `findByMarksGreaterThan`
- REST controller routes and Postman collection
- SQL scripts and illustrative output screenshots

## Prerequisites
Java 17+, Maven, MySQL 8+, and Postman.

## Setup MySQL
1. Start MySQL server.
2. Open MySQL Workbench or MySQL command line.
3. Run `sql/create_database.sql`, or execute:
   `CREATE DATABASE studentdb;`
4. Edit `src/main/resources/application.properties` and replace `CHANGE_ME_TO_YOUR_MYSQL_PASSWORD` with your MySQL root password.
5. Do not commit your real database password to a public repository.

## Run
From the project root:
```bash
mvn spring-boot:run
```
JPA will create/update the `students` table automatically based on the entity.

## Test with Postman
Import `postman/Day02_Student_JPA_API.postman_collection.json` and execute each request.

### Main API
- `GET /students`
- `GET /students/{id}`
- `POST /students`
- `DELETE /students/{id}`

### Derived-query API routes
- `GET /students/search/department/{department}`
- `GET /students/search/name/{studentName}`
- `GET /students/search/marks-greater-than/{marks}`

### Example POST JSON
```json
{
  "studentName": "Sirish Allam",
  "department": "CSE",
  "email": "sirish@example.com",
  "marks": 94.4
}
```

## Verify in MySQL
```sql
USE studentdb;
SELECT * FROM students;
SELECT * FROM students WHERE department = 'CSE';
SELECT * FROM students WHERE student_name = 'Sirish Allam';
SELECT * FROM students WHERE marks > 90;
```

## Note about screenshots
The PNGs in `screenshots/` are illustrative expected-output previews, not genuine captures from a live MySQL/Postman run. Run the application locally and capture actual output for a verified lab submission.
