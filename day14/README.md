# Iris Campus – Student Management System
## Day 14: React Forms & Composable Components

This React + Vite lab includes:
- Reusable controlled Student Registration Form
- Name, roll number, email, department, and gender fields
- Required-field, email-format, and roll-number validation
- Submitted student details displayed in reusable cards
- Uncontrolled textarea example using `useRef` to read its DOM value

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

## Concepts
- **Controlled component:** React state stores the input value; `value` and `onChange` keep the UI and state synchronized.
- **Uncontrolled component:** The DOM stores the value. `useRef` is used to read it when needed.
- **Composable components:** `FormField` and `StudentDetailsCard` are reusable UI components. The registration form receives an `onRegister` callback from its parent.
- **Validation:** Name, roll number, email, department, and gender are required. Email is checked with a basic format pattern. Roll number must contain 3–20 letters, digits, or hyphens.
- **Display:** Valid submitted students are stored in App state and rendered as cards.

## Project structure
```text
src/
  components/
    FormField.jsx
    StudentRegistrationForm.jsx
    StudentDetailsCard.jsx
    UncontrolledFormDemo.jsx
  App.jsx
  main.jsx
  styles.css
```
