# Spring Boot API integration contract

The React application expects a Spring Boot REST API at `http://localhost:8080/api` by default.

## Endpoints expected
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/students` | List all students |
| GET | `/api/students/search?keyword=...` | Search students |
| POST | `/api/students` | Register a student |
| PUT | `/api/students/{id}` | Update student |
| DELETE | `/api/students/{id}` | Delete student |

## Student JSON example
```json
{
  "name": "Aarav Mehta",
  "rollNumber": "IC-2025-101",
  "email": "aarav@iris-campus.edu",
  "department": "Computer Science",
  "year": 2
}
```

The API may return a JSON array for list/search. The React client also supports a Spring Page-like response containing a `content` array. Configure CORS in Spring Boot to allow `http://localhost:5173`.

If your controller uses different paths or property names, update `src/api/studentApi.js` and the form payload accordingly. This folder documents the integration contract; it is not a generated Spring Boot server implementation.
