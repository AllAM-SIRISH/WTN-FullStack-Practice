# Iris Campus Backend Architecture
```mermaid
flowchart TB
 C[Postman / Frontend] --> G[API Gateway :8080]
 G --> E[Eureka Discovery :8761]
 E --> S[Student :8081]
 E --> K[Course :8082]
 E --> M[Marks :8083]
 S --> DB1[(MySQL iris_student)]
 K --> DB2[(MySQL iris_course)]
 M --> DB3[(MySQL iris_marks)]
 S --> Q[(Kafka student-events)]
 Q --> S
 M -->|OpenFeign / LoadBalancer| S
 M -->|Circuit Breaker + discovery| K
```
Gateway routes by service name. Student registration persists to MySQL and emits a Kafka event.
Marks service stores student/course IDs as references rather than cross-service JPA relations.
