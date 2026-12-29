# Iris Campus – Student Management System
## Day 16: Context API & Routing

A Vite + React practice project demonstrating React Router navigation, nested/dynamic routes, shared authentication state with Context API, and protected dashboard access.

### Included exercises
1. Home, Students, Courses, About pages with shared navigation.
2. React Router routes and active navigation links.
3. `AuthContext` shares `user`, `login`, `logout`, and `isAuthenticated` across components.
4. Protected `/dashboard` route redirects guests to `/login`, then returns them to their originally requested route after demo sign-in.
5. Nested route `/students/:studentId` renders a student profile inside the directory page.
6. Dynamic student IDs and a not-found profile message.
7. Responsive Iris Campus UI and sample student/course data.

### Requirements
- Node.js 18+ (recommended)
- npm
- Visual Studio Code or another editor

### Run
```bash
npm install
npm run dev
```
Open the local URL shown by Vite (usually http://localhost:5173).

### Build
```bash
npm run build
npm run preview
```

### Demo authentication note
This lab uses a simple name-only demo login and does **not** implement secure credentials, backend sessions, or token storage. Use a real authentication API and server-side authorization for production.

### Route map
| Route | Purpose |
|---|---|
| `/` | Home |
| `/students` | Student directory |
| `/students/:studentId` | Nested dynamic student profile |
| `/courses` | Course catalog |
| `/about` | About Iris Campus |
| `/login` | Demo login |
| `/dashboard` | Protected student dashboard |
| `*` | 404 page |

### Learning outcomes
- Explain `BrowserRouter`, `Routes`, `Route`, `NavLink`, `Link`, `Outlet`, `Navigate`, and `useParams`.
- Understand nested and dynamic route matching.
- Create and consume shared state using `createContext`, `useContext`, and a provider.
- Implement a protected route and redirect unauthenticated visitors.
