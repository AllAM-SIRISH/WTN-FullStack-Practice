# GenAI-assisted backend review notes
Prompt: “Review this StudentService for correctness, security, maintainability and edge cases. Give actionable findings; don't claim tests were run.”

## Review findings
1. **In-memory storage:** Map data disappears when application restarts and is not shared across app instances. Use Spring Data JPA/database for durable storage.
2. **Thread safety:** LinkedHashMap is not safe for concurrent HTTP requests. Use a repository/database or concurrency-safe design.
3. **Email validation:** Duplicate check is case-insensitive, but email format/blank checks are not implemented in this Day 6 demo. Add Bean Validation annotations and `@Valid`.
4. **Marks rule:** This version doesn't enforce marks 0–100. Add validation or service guard and tests.
5. **API error model:** Error response currently only contains a message. A consistent error DTO with timestamp, status, path and validation details is preferable.
6. **Request DTOs:** Using entity/model objects directly as request and response types can expose fields unintentionally. Introduce DTOs.
7. **OpenAPI completeness:** POST request schema is documented; PUT should also have an explicit request body description/schema for consistency.
8. **Test coverage:** Existing smoke tests check Swagger docs and list route. Add CRUD, duplicate email, not-found, and validation tests.

## Suggested improvement plan
- Add `@Valid`, `@NotBlank`, `@Email`, `@NotNull`, `@DecimalMin`, `@DecimalMax`.
- Add tests for each exception and validation boundary.
- Replace in-memory Map with JPA repository.
- Use structured error responses and explicit request/response DTOs.
- Confirm Swagger UI and generated `/v3/api-docs` match the running endpoints.
