# Wipro TalentNext Hands-On Lab Report
## Day 16 – Context API & Routing
### Project
Iris Campus – Student Management System

### Objective
Build a multi-page React application with React Router navigation, nested/dynamic student routes, and shared authentication state using the Context API. Restrict the student dashboard to signed-in users.

### Exercises completed
- Created Home, Students, Courses, and About pages.
- Added shared responsive navigation with active route highlighting.
- Configured React Router using `BrowserRouter`, `Routes`, and `Route`.
- Created `AuthContext` and `AuthProvider` to share login/logout state.
- Added a protected dashboard route using `Outlet` and `Navigate`.
- Added a demo login page and return-to-requested-page redirect.
- Created nested dynamic student profiles at `/students/:studentId`.
- Used `useParams` to read student ID and render profile details.
- Added an unknown student and unmatched route experience.

### Implementation summary
`main.jsx` wraps the application in `BrowserRouter` and `AuthProvider`. `AuthContext.jsx` stores the current demo user and exposes authentication methods. `ProtectedRoute.jsx` checks authentication and redirects to the login page when needed. `App.jsx` declares the route hierarchy. The Students page uses an `Outlet` to display its nested StudentDetail route, and `StudentDetail.jsx` reads the ID with `useParams`.

### Test checklist
- [ ] Home page and navigation links open the correct pages.
- [ ] Students page lists sample students.
- [ ] Clicking a student opens a nested profile URL.
- [ ] Changing the ID in the URL loads a matching profile or not-found message.
- [ ] Visiting `/dashboard` while signed out redirects to `/login`.
- [ ] Entering a name signs in and opens the dashboard.
- [ ] Sign out removes dashboard access.
- [ ] Courses and About pages render correctly.
- [ ] Unknown URL shows the 404 page.
- [ ] `npm run build` completes successfully.

### Result
The source project demonstrates React Router, nested/dynamic routing, Context API, authentication state, and a protected route in the Iris Campus interface.

### Note
Demo login is for learning only; it is not production-grade authentication. Source and ZIP are prepared, but npm installation, build, and browser execution have not been verified.
