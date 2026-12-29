# Lab Report – Day 09: Circuit Breaker & Kafka

## Objective
Integrate Resilience4j circuit breaking and Kafka event messaging into Iris Campus.

## Implementation
- Eureka discovery and Spring Cloud Gateway routes
- OpenFeign Student lookup from Marks Service
- Resilience4j circuit breaker around Course Service request
- Configurable Course endpoint to simulate failure and reset
- Student registration Kafka producer and event consumer
- Kafka broker and Kafka UI via Docker Compose

## Expected observations
1. Normal Course response is returned while circuit is CLOSED.
2. Repeated failing calls cross the configured failure threshold.
3. Circuit opens; fallback is returned without a downstream call.
4. After wait duration, HALF_OPEN permits trial requests.
5. Healthy Course endpoint allows circuit to close again.
6. POST student registration produces a JSON event on `student-events`.

## Validation
Prepared educational project files. Execute Maven build and runtime tests locally;
no live broker or services were run during archive generation.
