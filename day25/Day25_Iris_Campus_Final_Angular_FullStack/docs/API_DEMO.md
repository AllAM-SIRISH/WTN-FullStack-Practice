# API Integration Demonstration

Base URL: `http://localhost:8080/api/students`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/students` | List all students |
| GET | `/api/students/{id}` | Get one student |
| POST | `/api/students` | Register student |
| PUT | `/api/students/{id}` | Update student |
| DELETE | `/api/students/{id}` | Delete student |

### Example POST body
```json
{
  "name": "Ananya Rao",
  "rollNumber": "KL2027CS101",
  "email": "ananya@example.com",
  "department": "Computer Science",
  "year": 4,
  "phone": "9876543210"
}
```

### Demo using curl
```bash
curl http://localhost:8080/api/students
```
```bash
curl -X POST http://localhost:8080/api/students   -H "Content-Type: application/json"   -d '{"name":"Ananya Rao","rollNumber":"KL2027CS101","email":"ananya@example.com","department":"Computer Science","year":4,"phone":"9876543210"}'
```
Use Postman or the frontend to demonstrate GET, PUT, and DELETE.
