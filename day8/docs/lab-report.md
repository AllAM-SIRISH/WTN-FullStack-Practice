# Lab Report – Day 08: Netflix OSS & Spring Cloud Gateway

## Aim
Configure Eureka service discovery, register Student/Course/Marks services, add OpenFeign and Spring Cloud LoadBalancer, create a gateway, and test discovery-based routing.

## Applications and ports
- Eureka Discovery Server: 8761
- API Gateway: 8080
- Student Service: 8081
- Course Service: 8082
- Marks Service: 8083

## Implementation
- Eureka server enabled using `@EnableEurekaServer`.
- Services use Eureka client and register using `spring.application.name`.
- API Gateway routes `/api/students/**`, `/api/courses/**`, and `/api/marks/**` to `lb://student-service`, `lb://course-service`, and `lb://marks-service`.
- Marks service uses an OpenFeign `StudentClient` with service name `student-service`; the LoadBalancer resolves the service instance from Eureka.

## Test procedure
1. Start Eureka.
2. Start Student, Course, and Marks services.
3. Open `http://localhost:8761` and confirm all three services appear.
4. Start API Gateway.
5. Call gateway routes from Postman.
6. Call `http://localhost:8083/api/marks-with-students/students` to test Feign discovery call from Marks to Student.

## Conclusion
This lab demonstrates registry-based service discovery, gateway routing, and a service-to-service call using OpenFeign. It is an educational baseline; persistent data, authentication, retries, circuit breakers, and production observability are not included.
