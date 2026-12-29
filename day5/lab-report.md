# Wipro TalentNext Lab – Day 05: Spring Testing & Mocking
**Project:** Iris Campus – Student Management System

## Objective
Use JUnit, Mockito and MockMvc to test the service and REST controller layers.

## Unit tests
- Student creation: mock repository save with `when().thenReturn()`, assert returned ID/name and verify save call.
- Retrieval: mock repository `findById`, assert student and verify invocation.
- Not found: return `Optional.empty()`, assert `StudentNotFoundException`.
- Deletion: verify repository delete for existing record.
- Missing delete: assert exception and verify delete is never called.

## Mockito concepts
- `@Mock`: creates mock StudentRepository
- `@InjectMocks`: injects repository mock into StudentService
- `when().thenReturn()`: defines mock behavior
- `verify()`: checks interactions

## MockMvc tests
- GET student JSON and status 200
- POST student JSON and status 201
- GET missing student and status 404
- DELETE student and status 204

## Result
Run `mvn test` to execute the test suite. Capture actual test output screenshots before submitting.
