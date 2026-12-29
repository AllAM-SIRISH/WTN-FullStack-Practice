# Wipro TalentNext Lab – Day 04: Exception Handling & Validation
**Project:** Iris Campus – Student Management System

## Objective
Implement custom exceptions, centralized REST exception handling and request validation.

## Implementation
1. StudentNotFoundException handles missing student IDs.
2. DuplicateStudentException handles repeated email addresses.
3. InvalidMarksException handles marks outside 0–100.
4. GlobalExceptionHandler uses `@RestControllerAdvice` and `@ExceptionHandler`.
5. Student name is validated using `@NotBlank` and `@Size`.
6. Email is validated using `@NotBlank` and `@Email`.
7. Marks are validated using `@NotNull`, `@DecimalMin` and `@DecimalMax`.
8. Controller methods use `@Valid` on request bodies.

## Status mapping
- Not found: 404
- Duplicate record: 409
- Invalid request / marks: 400
- Unexpected server exception: 500

## Result
The source project demonstrates the required exception handling and validation exercises. Run locally and capture real Postman screenshots before submitting.
