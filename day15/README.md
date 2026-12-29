# Iris Campus – Student Management System
## Day 15: HOC & Render Props

A React + Vite lab project demonstrating:
- `withLogger` Higher Order Component
- HOC wrapping `StudentList` and `CourseList`
- Render props pattern using a reusable `SearchController`
- Comparison of normal components, HOCs, and render props

## Requirements
- Node.js LTS (includes npm)
- VS Code or another code editor

## Run on Windows
1. Extract the ZIP.
2. Open the project folder in VS Code.
3. Open Terminal → New Terminal.
4. Run:
   ```bash
   npm install
   npm run dev
   ```
5. Open the local URL printed by Vite (usually `http://localhost:5173`).

## Build
```bash
npm run build
npm run preview
```

## Key concepts
- **Normal component:** Receives props and renders its UI.
- **HOC:** A function that takes a component and returns a new component with added behavior. This example logs renders, mount, and unmount events.
- **Render props:** A component uses a function prop (here, `children`) to pass shared state and behavior to caller-defined UI.
- The `withLogger` HOC forwards original props using `{...props}` so the wrapped component continues to receive its data.

Open browser DevTools → Console to see logger messages. React Strict Mode may cause effects to mount/clean up an extra time in development.

## Project structure
```text
src/
  components/
    StudentList.jsx
    CourseList.jsx
    RenderPropsDemo.jsx
  hoc/
    withLogger.jsx
  data/
    campusData.js
  App.jsx
  main.jsx
  styles.css
```
