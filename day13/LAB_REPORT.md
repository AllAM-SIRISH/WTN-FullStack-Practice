# Wipro TalentNext Hands-On Lab Report
## Day 13 – Events, Refs & Lifecycle
**Project:** Iris Campus – Student Management System

### Objective
Practice React event handlers, access DOM elements using `useRef`, and understand component lifecycle concepts through `useEffect`.

### Exercises implemented
1. **Events:** `onClick` counter buttons, controlled text input with `onChange`, and form submission with `onSubmit` and `preventDefault()`.
2. **Focus and read input:** `useRef` focuses/selects an input and reads `inputRef.current.value`.
3. **DOM access:** Another ref accesses an output paragraph and updates its `textContent` to demonstrate direct DOM access.
4. **Lifecycle concepts:** A child component logs mount, prop-update, and unmount/cleanup events in the browser console.
5. **useEffect equivalents:** Empty dependency array for mount-like behavior, dependency array for update-like behavior, and returned cleanup for unmount behavior.

### Concepts used
- Functional React components
- Event handlers and form events
- `useRef` and DOM node references
- `useEffect`, dependency arrays, cleanup functions
- Conditional rendering and component mount/unmount

### Result
A lab dashboard source project has been prepared with interactive demos, README, and this report.

### Test note
The project source and ZIP were generated. It has not been verified by running `npm install`, a Vite build, or browser tests in this environment.
