# Iris Campus – Student Management System
## Day 12: React Props & State

A beginner-friendly React + Vite lab app covering:
1. Passing Student ID, name, department, and marks through props.
2. A counter app using `useState`.
3. A marks calculator showing total, average, and Pass/Fail.
4. Student search using state, filtering by ID, name, or department.

## Requirements
- Node.js LTS (includes npm)
- VS Code or another code editor

## Run on Windows
1. Extract the ZIP folder.
2. Open the project folder in VS Code.
3. Open Terminal → New Terminal.
4. Run:
   ```bash
   npm install
   npm run dev
   ```
5. Open the local URL printed by Vite (usually `http://localhost:5173`).

## Production build
```bash
npm run build
npm run preview
```

## Learning notes
- **Props** are inputs passed from a parent component to a child component.
- **State** is data managed by a component. Updating state with a setter causes React to render the updated UI.
- The marks calculator uses 3 subjects, each out of 100. Pass is defined as 40 or above in every subject.
- Student search uses `useState` to store the search text and filters the student list as the text changes.

## Project structure
```text
src/
  components/
    Counter.jsx
    MarksCalculator.jsx
    StudentCard.jsx
    StudentDetails.jsx
    StudentSearch.jsx
  data/
    students.js
  App.jsx
  main.jsx
  styles.css
```
