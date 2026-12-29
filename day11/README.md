# Day 11 – Iris Campus React Fundamentals & Components

A Vite + React student directory demonstrating component composition, reusable components,
JSX, props, list rendering, and the usual React project structure.

## Prerequisites
Install Node.js LTS from https://nodejs.org/. npm is included with Node.js.
Check installation:
```bash
node --version
npm --version
```

## Run in VS Code
1. Extract ZIP and open this folder in VS Code.
2. Open Terminal → New Terminal.
3. Install dependencies:
```bash
npm install
```
4. Start Vite:
```bash
npm run dev
```
5. Open the localhost URL printed by Vite (usually http://localhost:5173).

Build production assets:
```bash
npm run build
npm run preview
```

## Structure
- `package.json` – project scripts and dependencies
- `index.html` – browser entry page and React root container
- `public/` – static assets (favicon)
- `src/main.jsx` – mounts React App into the root DOM element
- `src/App.jsx` – top-level component composition
- `src/components/` – Welcome, Header, Footer, StudentList, StudentDetails, reusable StudentCard
- `src/data/students.js` – five sample student records
- `src/styles.css` – responsive dashboard styling

## Component composition
`App` renders `Header`, `Welcome`, `StudentDetails`, `StudentList`, and `Footer`.
`StudentList` maps the five student records into reusable `StudentCard` components and passes
each student object using props. Each rendered card has a stable `key` based on student ID.

## Lab concepts
- Functional React components
- JSX syntax
- Import/export
- Props
- Reusable UI components
- Array `.map()` rendering and stable keys
- Basic responsive CSS
