# Day 05 – Spring Testing & Mocking | Iris Campus
Java 17 + Spring Boot 3.4.5 + JUnit 5 + Mockito + MockMvc.

## Lab requirements covered
- JUnit unit tests for StudentService: create, retrieval, not found, delete
- Mockito `@Mock` and `@InjectMocks`
- `when(...).thenReturn(...)`, `verify(...)`, `never()`, `assertThrows`
- REST MVC tests using `@WebMvcTest` and MockMvc for GET, POST, DELETE and 404 handling

## Run tests
From project root:
```bash
mvn test
```
Maven Surefire runs unit and MVC tests. This project uses an in-memory repository interface mocked in unit tests and a mocked service in MVC tests; no MySQL is needed.

## Test classes
- `src/test/java/com/iriscampus/service/StudentServiceTest.java`
- `src/test/java/com/iriscampus/controller/StudentControllerIntegrationTest.java`

## Notes
`@WebMvcTest` with MockMvc is a controller-layer integration/slice test: it exercises Spring MVC routing, JSON serialization, controller behavior and exception mapping while mocking the service. It does not start a real database or test repository persistence.
