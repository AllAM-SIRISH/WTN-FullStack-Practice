# Day 08 Architecture

## Discovery and gateway flow

```mermaid
flowchart TB
  Postman[Postman / Client] --> GW[Spring Cloud API Gateway :8080]
  GW -->|lb://student-service| ST[Student Service :8081]
  GW -->|lb://course-service| CO[Course Service :8082]
  GW -->|lb://marks-service| MA[Marks Service :8083]
  ST --> E[Eureka Discovery Server :8761]
  CO --> E
  MA --> E
  GW --> E
  MA -. OpenFeign service-name call .-> ST
```

- Eureka Server hosts the registry/dashboard.
- Each microservice registers using `spring.application.name`.
- Gateway uses `lb://service-name` URIs, resolved through discovery and Spring Cloud LoadBalancer.
- Marks service demonstrates OpenFeign calling the Student service by registered service name.
