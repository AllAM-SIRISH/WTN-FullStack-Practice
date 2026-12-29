# Day 08 – Iris Campus: Netflix OSS & Spring Cloud Gateway

A beginner-friendly Spring Cloud lab with Eureka discovery, three registered services, OpenFeign, Spring Cloud LoadBalancer, and API Gateway routing.

## Stack
- Java 17
- Spring Boot 3.4.5
- Spring Cloud 2024.0.1 (compatible release train for Boot 3.4.x)
- Maven
- Eureka, OpenFeign, Spring Cloud Gateway, LoadBalancer

## Folder layout
- `eureka-server/` – Eureka dashboard/registry on 8761
- `student-service/` – Student REST API on 8081
- `course-service/` – Course REST API on 8082
- `marks-service/` – Marks REST API on 8083; Feign calls Student service
- `api-gateway/` – gateway on 8080
- `postman/` – Postman collection
- `docs/` – architecture and lab report

## Start order
Run each application in its own terminal from its folder using `mvn spring-boot:run`.

1. `eureka-server`
2. `student-service`
3. `course-service`
4. `marks-service`
5. `api-gateway`

## Eureka dashboard
Open: `http://localhost:8761`

Wait several seconds for service registration. Expected registered application names:
- `STUDENT-SERVICE`
- `COURSE-SERVICE`
- `MARKS-SERVICE`
- `IRIS-API-GATEWAY` (gateway also registers)

## Test through API Gateway
- `GET http://localhost:8080/api/students`
- `GET http://localhost:8080/api/students/1`
- `GET http://localhost:8080/api/courses`
- `GET http://localhost:8080/api/courses/101`
- `GET http://localhost:8080/api/marks`
- `GET http://localhost:8080/api/marks/student/1`

## Test OpenFeign + discovery
- `GET http://localhost:8083/api/marks-with-students/students`
- `GET http://localhost:8083/api/marks-with-students/students/1`

These endpoints run in Marks service and call Student service by the registered service name through Feign and LoadBalancer.

## Postman
Import `postman/Day08-Eureka-Gateway-Feign.postman_collection.json`.

## Troubleshooting
- Confirm Java 17+ and Maven are installed.
- Ensure ports 8080, 8081, 8082, 8083, and 8761 are free.
- Start Eureka before services; wait for registration before calling gateway.
- If a service does not appear, check its `application.properties` and Eureka URL.
- Maven needs internet access the first time to download dependencies.

## Scope
This is a learning project with in-memory sample records. It demonstrates discovery and routing but does not include database persistence, authentication, Docker, circuit breakers, or production security.
