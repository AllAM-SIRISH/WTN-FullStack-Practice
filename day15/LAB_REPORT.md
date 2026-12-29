# Wipro TalentNext Hands-On Lab Report
## Day 15 – HOC & Render Props
**Project:** Iris Campus – Student Management System

### Objective
Understand component reuse patterns in React by implementing a Higher Order Component, wrapping existing lists, creating a render props example, and comparing the approaches.

### Exercises implemented
1. **Higher Order Component:** `withLogger` accepts a component and returns a wrapper that logs render and mount/unmount events.
2. **Wrap StudentList and CourseList:** Both components are wrapped by the same HOC without changing their original list implementations.
3. **Render props:** `SearchController` stores search query state and passes query, setter, and filtered students to a render function supplied through `children`.
4. **Pattern comparison:** The dashboard compares normal components, HOCs, and render props by how they work and their suitable use cases.

### Concepts used
- Functional components and props
- Component composition
- Higher Order Components
- Render props and function-as-children
- `useState` and `useEffect`
- Prop forwarding and reusable behavior

### Result
A React lab project has been prepared with HOC-wrapped student/course lists, an interactive render-props search example, a comparison table, README, and this report.

### Test note
The project source and ZIP were generated. It has not been verified by running `npm install`, a Vite build, or browser tests in this environment.
