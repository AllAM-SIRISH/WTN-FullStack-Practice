# Module Dependencies

## Monolith dependency map

| Module | Depends on | Reason |
|---|---|---|
| Student | Department | A student is assigned to a department |
| Course | Student (enrollment reference) | A course can list enrolled student IDs |
| Marks | Student, Course | Marks belong to a student for a course |
| Department | None in this simple model | Department is a reference/master module |

### Dependency diagram
```mermaid
flowchart LR
    Department --> Student
    Student --> Course
    Student --> Marks
    Course --> Marks
```

This is a conceptual dependency map. The sample code uses IDs to represent relationships and avoids deep object coupling.

## Why split?
- Separate deployment and release schedules
- Isolate failures and scale a service independently
- Let teams own different business capabilities
- Trade-offs: network calls, operational complexity, distributed tracing, data consistency, and deployment management
