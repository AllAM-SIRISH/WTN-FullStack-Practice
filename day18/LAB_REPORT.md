# Wipro TalentNext Hands-On Lab Report
## Day 18 – TypeScript Fundamentals
### Project
Iris Campus – Student Management System

### Objective
Install and practice TypeScript fundamentals and object-oriented programming, then create and display an array of Student objects.

### Exercises completed
1. Added TypeScript to the npm project and configured `tsconfig.json`.
2. Declared typed variables using string, number, and boolean.
3. Created typed arrays for topics and marks.
4. Implemented functions with parameter and return types.
5. Practiced loops and conditions for totals, averages, grades, and pass/fail.
6. Created `StudentRecord` and `Reportable` interfaces.
7. Implemented a `Student` class with properties, constructor, and methods.
8. Implemented `HonoursStudent` inheritance, `super`, and method overriding.
9. Created an array of Student instances and converted them to typed records.
10. Rendered student data and marks in a responsive Iris Campus directory UI.

### Implementation summary
`student.ts` defines the interface contracts and classes. `fundamentals.ts` contains typed utility functions. `main.ts` creates variables and student objects, runs calculations, and renders the collection into the page. Vite serves the TypeScript entry point during development.

### Test checklist
- [ ] `npm install` installs TypeScript and Vite dependencies.
- [ ] `npx tsc --version` prints the installed TypeScript version.
- [ ] `npm run typecheck` completes without type errors.
- [ ] `npm run dev` displays the Iris Campus lab.
- [ ] Student cards render from the Student object array.
- [ ] Grades and averages match the marks data.
- [ ] Honours student shows the inherited and specialised details.
- [ ] `npm run build` completes successfully.

### Result
The project demonstrates TypeScript type annotations, functions, arrays, control flow, classes, interfaces, inheritance, and rendering a collection of Student objects.

### Note
Source and ZIP are prepared, but npm installation, type-check, build, and browser execution have not been verified.
