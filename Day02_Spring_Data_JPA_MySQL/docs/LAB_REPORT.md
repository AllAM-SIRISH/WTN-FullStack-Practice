# Day 02 Lab Report — Spring Data JPA & MySQL

**Project:** Iris Campus Student Management

## Objective
Connect Spring Boot to MySQL using Spring Data JPA, persist Student records, and test standard and derived repository queries.

## Entity fields
studentId (generated Long primary key), studentName, department, email (unique), marks.

## Repository
`StudentRepository extends JpaRepository<Student, Long>` gives built-in save, findAll, findById, deleteById, and other CRUD methods. Derived query methods:
- `findByDepartment(String department)`
- `findByStudentName(String studentName)`
- `findByMarksGreaterThan(double marks)`

## Database configuration
Database: studentdb
Table: students
Connection: jdbc:mysql://localhost:3306/studentdb
Hibernate schema generation: update

## API routes
GET /students
GET /students/{id}
POST /students
DELETE /students/{id}
GET /students/search/department/{department}
GET /students/search/name/{studentName}
GET /students/search/marks-greater-than/{marks}

## Verification
Run the app, use Postman collection, then run `SELECT * FROM students;` in MySQL Workbench. SQL scripts are included.

## Result
The application is prepared to persist and query student records using Spring Data JPA and MySQL. The included screenshots are illustrative previews, not actual live execution captures.
