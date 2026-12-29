# Day 06 – OpenAPI & Backend Evaluation | Iris Campus
Java 17 + Spring Boot 3.4.5 + Springdoc OpenAPI 2.8.6. This day's standalone demo uses in-memory storage, so no MySQL setup is needed.

## Exercises
- Springdoc OpenAPI integration
- GET, POST, PUT and DELETE API documentation
- Operation summaries/descriptions, path parameters, response status codes and Student schema
- Swagger UI endpoint testing
- GenAI-style test case draft and service code review notes

## Run
```bash
mvn spring-boot:run
```
Open Swagger UI: `http://localhost:8080/swagger-ui.html`
Open raw OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Endpoints
- GET `/api/students`
- GET `/api/students/{id}`
- POST `/api/students`
- PUT `/api/students/{id}`
- DELETE `/api/students/{id}`

## Sample request body
```json
{"studentName":"Ananya Rao","email":"ananya@example.com","marks":91.5}
```

## Evaluation notes
- Use Swagger UI's Try it out feature to invoke each endpoint.
- Data is stored in an in-memory Map and resets after restart.
- Review `docs/genai-api-test-cases.md` and `docs/genai-code-review.md`. These are AI-assisted draft artifacts for human review, not proof of actual GenAI tool execution.
- Run `mvn test` for the included smoke tests.
- `screenshots-preview/` images are illustrative expected-output previews, not live Swagger UI screenshots. Capture actual screenshots locally before submission.
