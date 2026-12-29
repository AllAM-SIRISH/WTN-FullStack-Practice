# Day 21 – Component Communication & Lifecycle
## Iris Campus – Student Management System

Angular standalone demo for parent-child component communication, reusable student cards, and lifecycle hooks.

## Prerequisites
- Node.js LTS and npm
- VS Code
- Angular CLI optional: `npm install -g @angular/cli`

## Run
Extract ZIP and open the folder in VS Code terminal:
```bash
npm install
npm start
```
Angular normally opens `http://localhost:4200`.

## Lab coverage
- ParentComponent and ChildComponent
- Pass student records to child with `@Input()`
- Send selected student to parent with `@Output()` and `EventEmitter`
- Reusable `StudentCardComponent`
- Lifecycle hooks: `ngOnInit`, `ngOnChanges`, `ngOnDestroy`
- `console.log()` lifecycle traces in browser developer console

## Observe lifecycle
Open browser DevTools (F12) → Console. Select students and use the “Destroy child demo” / “Create child demo” control to see hook logs. Changing the selected record updates the child input and triggers `ngOnChanges`. `ngOnInit` logs on initial creation; `ngOnDestroy` logs when the child is removed.

This is a frontend demonstration using sample in-memory data; no backend/database is connected.
