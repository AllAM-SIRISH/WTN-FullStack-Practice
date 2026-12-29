# Wipro TalentNext Hands-On Lab Report
## Day 14 – React Forms & Composable Components
**Project:** Iris Campus – Student Management System

### Objective
Create a reusable student registration form, demonstrate controlled and uncontrolled components, validate submitted data, and display registered student details.

### Exercises implemented
1. **Reusable Student Registration Form:** Name, roll number, email, department, and gender fields.
2. **Controlled inputs:** Form values are managed with `useState` and updated using `onChange`.
3. **Uncontrolled input:** A note textarea uses `useRef` to read its DOM value during form submission.
4. **Validation:** Required fields are checked; email format and roll number length/characters are validated. Inline error messages are displayed.
5. **Submitted details:** Successful registrations are passed to the parent through an `onRegister` callback and displayed using reusable student detail cards.

### Concepts used
- React functional components and JSX
- Props and callback functions
- Controlled and uncontrolled components
- `useState` and `useRef`
- Form submit handling and `preventDefault()`
- Conditional rendering, reusable components, and basic validation

### Result
A React form lab project has been prepared with a responsive registration interface, validation, submitted student cards, README, and lab report.

### Test note
The project source and ZIP were generated. It has not been verified by running `npm install`, a Vite build, or browser tests in this environment.
