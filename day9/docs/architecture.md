# Day 09 Architecture

```mermaid
flowchart LR
  P[Postman / Client] --> G[API Gateway :8080]
  G --> E[Eureka :8761]
  E --> S[Student Service :8081]
  E --> C[Course Service :8082]
  E --> M[Marks Service :8083]
  S --> K[(Kafka :9092)]
  K --> S
  M -->|OpenFeign| S
  M -->|CircuitBreaker + LoadBalancer| C
  M -. fallback when Course fails .-> F[Fallback response]
```

Student registration is a REST request and also produces a `StudentRegisteredEvent` to
`student-events`. The listener logs the event for this lab. Marks Service demonstrates
synchronous service-to-service calls to Student and Course services.
