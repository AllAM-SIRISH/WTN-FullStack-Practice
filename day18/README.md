# Iris Campus – Student Management System
## Day 18: TypeScript Fundamentals

A TypeScript + Vite learning project covering typed variables, arrays, functions, conditions, loops, classes, constructors, methods, interfaces, inheritance, and an array of Student objects.

### Install TypeScript and project dependencies
```bash
npm install
```
TypeScript is included as a project dependency. Check the installed compiler:
```bash
npx tsc --version
```

### Run the UI
```bash
npm run dev
```
Open the Vite URL shown in the terminal (usually `http://localhost:5173`).

### Type-check and build
```bash
npm run typecheck
npm run build
```

### Files
- `src/main.ts` — typed variables, arrays, loops, conditions, function calls, object list, and UI rendering.
- `src/student.ts` — `StudentRecord` and `Reportable` interfaces, `Student` class, and inherited `HonoursStudent` class.
- `src/fundamentals.ts` — typed utility functions for grade, pass/fail, average, filtering, and formatting.
- `src/styles.css` — responsive Iris Campus lab UI.
- `tsconfig.json` — strict TypeScript compiler configuration.

### Key concepts
- `string`, `number`, `boolean`, and typed arrays such as `number[]`.
- Function parameter and return types.
- `for...of`, indexed `for`, `if/else`, and array filtering.
- Class properties and constructor parameter properties.
- Methods, interfaces, optional properties, inheritance, and method overriding.
- Build an array of Student class instances, convert them to records, and render them.

### Notes
This project uses Vite to compile and serve TypeScript in the browser. Source and ZIP are prepared, but npm installation, type-check, build, and browser execution have not been verified.
