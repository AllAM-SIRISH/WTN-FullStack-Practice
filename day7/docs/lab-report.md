# Lab Report – Day 07: Introduction to Microservices

## Aim
Build a monolithic Student Management application with Student, Course, Marks, and Department modules; identify module dependencies; then split Student, Course, and Marks into independently running services.

## Software
Java 17, Spring Boot 3.4.5, Maven, Postman.

## Monolith implementation
One Spring Boot application runs on port 8080. It exposes APIs for students, courses, marks, and departments. Sample data is held in memory.

## Microservices implementation
- Student Service – port 8081
- Course Service – port 8082
- Marks Service – port 8083

Each service is a separate Spring Boot project and can be started and tested without starting the others.

## Monolithic vs Microservices

| Monolith | Microservices |
|---|---|
| One application/package | Multiple independently deployable services |
| Usually one deployment unit | Each service deployed independently |
| Internal method/module calls | Service APIs and possible network calls |
| Simpler local setup and debugging | More infrastructure and monitoring required |
| Scaling often applies to whole app | Services can be scaled separately |
| Shared code/data may tightly couple modules | Service ownership and data boundaries can reduce coupling |

## Verification
Start each app and call its GET endpoints using Postman or curl. Check that the expected JSON response is returned. Since sample data is in memory, it resets on restart.

## Conclusion
The lab demonstrates a monolith containing four modules and a basic decomposition into three independent REST services. It introduces service boundaries and separate ports without adding advanced distributed-system infrastructure.
