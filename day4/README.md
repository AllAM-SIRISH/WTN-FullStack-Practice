# Day 04 – Exception Handling & Validation | Iris Campus
Spring Boot 3.4.5, Java 17. This lab uses an in-memory map so you can focus on validation and exception handling; it does not require MySQL.

## Implemented
- `StudentNotFoundException` → HTTP 404
- `DuplicateStudentException` → HTTP 409
- `InvalidMarksException` → HTTP 400
- `@RestControllerAdvice` global handler and individual `@ExceptionHandler` methods
- Bean validation on student name, email and marks using `@Valid`, `@NotBlank`, `@Size`, `@Email`, `@NotNull`, `@DecimalMin`, `@DecimalMax`
- CRUD REST API with duplicate-email checking and ID lookup/update/delete

## Run
1. Install Java 17+ and Maven.
2. Open project root in terminal.
3. Run `mvn spring-boot:run`.
4. Base URL: `http://localhost:8080/api/students`

## Postman tests
### Valid create — POST /api/students
```json
{"studentName":"Ananya Rao","email":"ananya@example.com","marks":91.5}
```
Expected: 200 response with generated ID and student data.

### Invalid name/email/marks — POST /api/students
```json
{"studentName":"","email":"not-an-email","marks":120}
```
Expected: 400 Bad Request with field-level validation errors.

### Duplicate email
POST the valid sample twice. Second request returns 409 Conflict.

### Not found
GET `/api/students/999` returns 404. DELETE `/api/students/999` also returns 404.

### Invalid marks exception
The DTO validation normally rejects out-of-range marks before service logic. The service-level `InvalidMarksException` is included as a defensive business-rule check and can be exercised if validation is bypassed internally.

## Example validation response
```json
{
  "status":400,
  "error":"Bad Request",
  "message":"Validation failed",
  "fieldErrors":{
    "studentName":"Student name is required",
    "email":"Please provide a valid email address",
    "marks":"Marks cannot exceed 100"
  }
}
```
The timestamp field is generated dynamically.

## Lab report
See `lab-report.md`. `screenshots-preview/` contains illustrative expected-output previews only, not live Postman screenshots. Capture genuine output after running locally.
