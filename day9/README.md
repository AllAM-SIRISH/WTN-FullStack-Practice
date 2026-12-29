# Day 09 – Iris Campus: Circuit Breaker & Kafka

Educational Spring Cloud microservices lab using Java 17, Maven, Spring Boot 3.4.5,
Spring Cloud 2024.0.1, Resilience4j, Spring Kafka, and Docker Compose.

## Modules
- `eureka-server` – Eureka registry on 8761
- `student-service` – REST API on 8081; publishes registration events to Kafka
- `course-service` – REST API on 8082; intentionally configurable failure endpoint
- `marks-service` – REST API on 8083; OpenFeign client calls Student Service and
  Resilience4j CircuitBreaker wraps Course Service calls
- `api-gateway` – Spring Cloud Gateway on 8080, routes by Eureka service ID
- `docker-compose.yml` – Kafka broker (KRaft single-node) and Kafka UI
- `docs/` – architecture, state-machine notes, lab report, Postman collection

## Prerequisites
JDK 17, Maven 3.9+, Docker Desktop, and Postman. Make sure Docker Desktop is running.

## Start Kafka
From project root:
```bash
docker compose up -d
```
Kafka UI: http://localhost:8090 (topic `student-events` is created automatically by
the Kafka container's init command only if you create it manually; see below).
Create topic:
```bash
docker exec -it iris-kafka kafka-topics --bootstrap-server localhost:9092 --create --topic student-events --partitions 1 --replication-factor 1
```
If it already exists, Kafka reports that; that's fine.

## Run services
Open a separate terminal in each module and run `mvn spring-boot:run` in this order:
1. `eureka-server`
2. `student-service`
3. `course-service`
4. `marks-service`
5. `api-gateway`

Eureka dashboard: http://localhost:8761
Gateway: http://localhost:8080

## API tests
- Register student (publishes Kafka event): `POST http://localhost:8080/api/students`
  JSON: `{"id":101,"name":"Asha","department":"CSE"}`
- List students: `GET http://localhost:8080/api/students`
- Course health: `GET http://localhost:8080/api/courses/health`
- Simulate Course Service failure: `GET http://localhost:8082/api/courses/fail`
- Circuit-breaker call (Marks -> Course): `GET http://localhost:8083/api/marks/course-status`
  Initially returns course response; after repeated failures returns fallback.
- Student data from Marks via OpenFeign: `GET http://localhost:8083/api/marks/student/101`
- Kafka consumer log: check `student-service` console for received event; consumer is included
  in Student Service as a demo event listener. Kafka UI topic view: http://localhost:8090

## Circuit breaker states
- CLOSED: calls pass through; failures are recorded.
- OPEN: calls are short-circuited and fallback responds.
- HALF_OPEN: after configured wait duration, a limited number of trial calls are permitted.
Defaults in Marks Service: sliding window 5 calls, failure rate threshold 50%, open wait 10 seconds,
2 half-open calls. Call `/api/courses/fail` then repeatedly `/api/marks/course-status`.
Use `/api/courses/reset` to restore normal response.

## Troubleshooting
- Services must be registered with Eureka before gateway discovery routes work.
- Kafka requires Docker Desktop and host port 9092 available.
- If Maven dependency resolution fails, check internet and rerun `mvn -U package`.
- This educational source is provided as a prepared project; run `mvn test`/`mvn package`
  locally to validate against your installed environment.
