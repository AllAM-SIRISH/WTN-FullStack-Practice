# Day 10 Backend Mini Project – Lab Report
## Aim
Build a Student Management microservices backend with discovery, gateway routing, fault tolerance,
event messaging, persistent storage, API docs, and automated tests.
## Services
Eureka :8761; Gateway :8080; Student :8081; Course :8082; Marks :8083.
## Technologies
Java 17, Spring Boot 3.4.5, Spring Cloud 2024.0.1, Spring Data JPA, MySQL, Kafka,
Eureka, Gateway, OpenFeign, LoadBalancer, Resilience4J, Springdoc OpenAPI, JUnit 5, Mockito.
## Validation checklist
- [ ] Build each Maven module
- [ ] Register services in Eureka
- [ ] Test CRUD routes through Gateway using Postman
- [ ] Confirm MySQL tables and saved data
- [ ] Publish and consume student-events
- [ ] Trigger Course failure and observe fallback/circuit breaker
- [ ] Open each service Swagger UI
- [ ] Run JUnit/Mockito tests
