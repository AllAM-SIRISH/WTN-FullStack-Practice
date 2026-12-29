# Architecture – Day 07

## Monolithic application

```mermaid
flowchart TB
    Client[Web Client / Postman] --> App[Single Spring Boot Application :8080]
    App --> Student[Student Module]
    App --> Course[Course Module]
    App --> Marks[Marks Module]
    App --> Dept[Department Module]
    Student --> Dept
    Course --> Student
    Marks --> Student
    Marks --> Course
    Student --> DB[(Shared data layer / in-memory store)]
    Course --> DB
    Marks --> DB
    Dept --> DB
```

All four business modules are packaged and deployed together in one application process. For this lab, the data layer is an in-memory sample store.

## Microservices version

```mermaid
flowchart TB
    Client[Postman / Client]
    Client --> S[Student Service :8081]
    Client --> C[Course Service :8082]
    Client --> M[Marks Service :8083]
    S --> SD[(Student service data)]
    C --> CD[(Course service data)]
    M --> MD[(Marks service data)]
```

Each service is a separate Spring Boot application with its own process, port, codebase folder, and API. The introductory exercise keeps data in memory and does not yet add inter-service communication.
