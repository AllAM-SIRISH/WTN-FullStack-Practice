# Day 20 – Angular Directives & Pipes
## Iris Campus – Student Management System

Angular standalone lab app demonstrating modern control flow (`@if`, `@for`, `@switch`), structural directives (`*ngIf`, `*ngFor`, `*ngSwitch`), `ngClass`, `ngStyle`, built-in pipes, and a searchable/filterable student directory.

## Prerequisites
- Node.js LTS and npm
- Angular CLI (optional global install): `npm install -g @angular/cli`
- VS Code

## Run
Extract the ZIP, open the folder in VS Code terminal:
```bash
npm install
npm start
```
Open the URL printed by Angular CLI, usually http://localhost:4200.

## Lab features
- Switch between modern Angular control flow and classic structural directive examples
- `@if`, `@for`, `@switch`, `*ngIf`, `*ngFor`, `*ngSwitch`
- Dynamic `ngClass` status labels and `ngStyle` card accents
- UpperCasePipe, LowerCasePipe, DatePipe, CurrencyPipe, DecimalPipe
- Student directory with department filter, search and active/inactive status
- Summary counts and sample student details

Student records are sample data held in component memory; no database is connected.
