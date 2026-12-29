# Day 22 – Angular Services & Dependency Injection
## Iris Campus – Student Management System

This Angular lab moves student data and CRUD operations into an injectable `StudentService`, demonstrates Angular dependency injection, and includes an optional Spring Boot REST API connection using `HttpClient`.

## Prerequisites
- Node.js LTS and npm
- VS Code
- Angular CLI optional: `npm install -g @angular/cli`
- Spring Boot backend for API mode (optional)

## Run frontend demo
Extract ZIP, open folder in VS Code terminal:
```bash
npm install
npm start
```
Angular normally serves at http://localhost:4200.

The app starts in **Local Demo** mode using `StudentService` sample data. Switch to **Spring API** mode to use HTTP calls. Configure API URL in `src/app/services/student.service.ts`.

## Expected Spring Boot REST endpoints
The Angular service expects:
- `GET /api/students`
- `GET /api/students/{id}`
- `POST /api/students`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}`

Example student JSON:
```json
{
  "id": 101,
  "name": "Aarav Sharma",
  "rollNo": "IC2026-1042",
  "department": "Computer Science",
  "year": 3,
  "email": "aarav@iris.edu"
}
```
Backend must allow CORS from `http://localhost:4200`. Add a Spring Boot `@CrossOrigin(origins = "http://localhost:4200")` or equivalent global CORS configuration.

## Lab coverage
- `StudentService` with `getStudents`, `getStudentById`, `addStudent`, `updateStudent`, `deleteStudent`
- `providedIn: 'root'` singleton service
- Constructor injection into component
- Move sample student data out of component
- `HttpClient` and `HttpClientModule`/`provideHttpClient()` configuration
- CRUD UI, API/local mode, loading and error feedback
- Dependency Injection explanation

## Dependency Injection
Angular creates and manages the service instance. The component declares it as a constructor dependency instead of creating it with `new StudentService()`. This keeps data logic reusable and components focused on UI.

No Spring Boot backend is bundled. API mode needs a compatible running backend.
