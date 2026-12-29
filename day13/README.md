# Iris Campus – Student Management System
## Day 13: Events, Refs & Lifecycle

This React + Vite lab demonstrates:
- React event handlers: `onClick`, `onChange`, `onSubmit`
- `useRef` to focus/select an input and read its value
- DOM element access through refs
- Class component lifecycle concepts and equivalent `useEffect` patterns
- Effect cleanup when a component unmounts

## Requirements
- Node.js LTS (includes npm)
- VS Code or another editor

## Run on Windows
1. Extract the ZIP.
2. Open the folder in VS Code.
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

## Lifecycle explanation
- `componentDidMount`: run an effect after the component mounts. A common pattern is `useEffect(() => { ... }, [])`.
- `componentDidUpdate`: run an effect when selected props/state change. Pattern: `useEffect(() => { ... }, [value])`.
- `componentWillUnmount`: return a cleanup function from an effect. React runs it before unmounting and before rerunning an effect whose dependencies changed.
- These are functional-component equivalents, not literal class lifecycle methods. In React Strict Mode development, effects may mount/clean up an extra time to help detect unsafe side effects.

## Project structure
```text
src/
  components/
    EventPlayground.jsx
    UseRefDemo.jsx
    LifecycleDemo.jsx
  App.jsx
  main.jsx
  styles.css
```
