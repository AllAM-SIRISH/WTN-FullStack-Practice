# Iris Campus – Student Management System
## Day 17: Node.js & React Backend Integration

A React + Vite student CRUD interface using Axios to connect to a Spring Boot REST API, plus standalone Node.js `http` module exercises.

### React mini-project features
- Student registration (Create)
- Student listing (Read)
- Update student records (Update)
- Delete student records (Delete)
- Search by keyword (Search)
- Loading indicator, error banner, retry, and success notifications
- Responsive Iris Campus dashboard UI
- Axios API service separated from UI components
- Configurable API base URL through `.env`

### Spring Boot API contract
The client expects:
- `GET /api/students`
- `GET /api/students/search?keyword=...`
- `POST /api/students`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}`

See `spring-boot-backend/README.md` for the JSON shape, endpoint contract, and CORS note. A Spring Boot server is not bundled in this ZIP; the React app connects to your existing backend. If it is not running, the interface will show an API error rather than silently switching to fake records.

### Run React
```bash
npm install
npm run dev
```
Open the Vite URL shown in the terminal (usually `http://localhost:5173`).

### Configure API URL
Copy `.env.example` to `.env` and update `VITE_API_BASE_URL` if needed. Restart Vite after changing environment values.

### Run Node.js HTTP demo
In a second terminal:
```bash
npm run server:demo
```
Then open `http://localhost:3001/api/students` or `http://localhost:3001/api/info`.
The Node demo uses `node:http` and returns student JSON. It is a separate learning server; the React CRUD app is wired to the Spring Boot API contract.

### Node concepts demonstrated
- **Modules:** ES module imports/exports and reusable files.
- **npm:** package manifest, dependencies, and scripts.
- **Buffers:** convert UTF-8 text into bytes and back.
- **Streams:** read and pipe file data in chunks.
- **File system:** asynchronously write/read JSON files.
- **HTTP:** create a server, handle methods/paths, send JSON, and support CORS for the demo.

### Important
This is a hands-on learning mini-project. Source and ZIP are prepared, but npm installation, build, API connection, and browser execution have not been verified. Make sure your Spring Boot API has matching endpoints and CORS enabled. No fake API fallback is used.
