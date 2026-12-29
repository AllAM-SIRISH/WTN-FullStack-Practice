# Wipro TalentNext Hands-On Lab Report
## Day 17 – Node.js & React Backend Integration
### Project
Iris Campus – Student Management System

### Objectives
- Create a basic Node.js HTTP server that returns student JSON.
- Practice modules, npm, buffers, streams, and file system.
- Connect a React frontend to REST APIs using Axios.
- Complete student registration, listing, update, delete, and search.
- Display loading, error, retry, and success states.

### Exercises implemented
1. Node HTTP server in `node-demo/server.js` using `node:http`.
2. JSON student response at `/api/students`.
3. Additional `/api/info` and streamed `/api/student-file` routes.
4. Buffer encoding/decoding in `buffer-demo.js`.
5. File read/write using `node:fs/promises` in `file-system-demo.js`.
6. Stream file data using `createReadStream` in `stream-demo.js`.
7. ES module export/import example in `modules-demo.js`.
8. React Axios service in `src/api/studentApi.js`.
9. Student registration, listing, editing, deleting, and keyword search UI.
10. Loading spinner, backend error display, retry, and success message.
11. Responsive mini-project layout and Spring API contract documentation.

### Architecture
React UI → Axios service → Spring Boot REST API → database.

The Node HTTP sample is a separate practice server for understanding core Node concepts. It does not replace the Spring Boot CRUD API.

### API contract
- `GET /api/students`
- `GET /api/students/search?keyword=...`
- `POST /api/students`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}`

### Test checklist
- [ ] Node demo starts and `/api/students` returns JSON.
- [ ] `/api/info` returns server information.
- [ ] File-system demo writes and reads a JSON file.
- [ ] Buffer demo prints encoded bytes and decoded text.
- [ ] Stream demo prints chunks and end notification.
- [ ] React loads students from Spring Boot.
- [ ] Register a new student and verify it appears in the list.
- [ ] Search for a student by keyword.
- [ ] Edit a student and verify changes.
- [ ] Delete a student after confirmation.
- [ ] Loading, error, retry, and success messages behave as expected.
- [ ] `npm run build` completes.

### Result
The project source demonstrates Node.js fundamentals and a React-to-Spring-Boot CRUD integration pattern for a student management mini-project.

### Limitations
A Spring Boot backend is not bundled; the React client requires a backend matching the documented API contract. Source and ZIP are prepared, but npm installation, build, API connection, and browser execution have not been verified.
