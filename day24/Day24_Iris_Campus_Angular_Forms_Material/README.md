# Iris Campus — Day 24: Angular Forms & Material

Angular 19 standalone frontend using Angular Material, template-driven forms, reactive forms, client-side validation, and Spring Boot/MySQL API integration.

## Lab coverage
- Template-driven Student Registration form (`NgForm`, `ngModel`)
- Reactive form (`FormGroup`, `FormControl`, `Validators`)
- Required, minimum length, email, regex pattern, min/max numeric validation
- Field-level validation messages and invalid-submit prevention
- Submit student records to Spring Boot REST API
- Angular Material: MatToolbar, MatSidenav, MatTable, MatPaginator, MatSort, MatFormField, MatInput, MatButton, MatDialog
- Student directory with pagination, sorting and confirmation dialog
- Responsive campus admin layout and loading/error feedback

## Requirements
Node.js/npm, Java 17+, Maven, MySQL 8+.

## Database
Create database:
```sql
CREATE DATABASE iris_campus;
```
Set your MySQL password in `spring-backend/src/main/resources/application.properties`.

## Start Spring Boot
```bash
cd spring-backend
mvn spring-boot:run
```
API runs at `http://localhost:8080/api/students`. The backend seeds demo students if the table is empty.

## Start Angular in a separate terminal
```bash
cd angular
npm install
npm start
```
Open `http://localhost:4200`.

## Pages
- `/home` — overview
- `/students` — Material table with sorting, paginator and dialog delete confirmation
- `/template-form` — template-driven registration
- `/reactive-form` — reactive registration

CORS is configured for localhost:4200.

**Verification note:** The source ZIP has not been checked with npm install, Maven build, or browser/API tests in this environment.
