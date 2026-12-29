import StudentDetails from './components/StudentDetails';
import Counter from './components/Counter';
import MarksCalculator from './components/MarksCalculator';
import StudentSearch from './components/StudentSearch';
import { students } from './data/students';

export default function App() {
  const sample = students[0];
  return (
    <main className="app-shell">
      <header className="hero">
        <div className="brand"><div className="brand-mark">I</div><span>Iris Campus <small>Student Management</small></span></div>
        <div className="hero-copy"><p className="eyebrow">DAY 12 · REACT LAB</p><h1>Props & <span>State</span></h1><p>Pass student data between components and build interactive features with React state.</p></div>
        <div className="hero-stats"><div><strong>4</strong><span>Lab exercises</span></div><div><strong>{students.length}</strong><span>Sample students</span></div><div><strong>React 18</strong><span>Vite powered</span></div></div>
      </header>

      <section className="panel">
        <div className="panel-heading"><div><p className="eyebrow">Exercise 1 · Props</p><h2>Student Details</h2><p className="subheading">The parent passes student fields to this component as props.</p></div><span className="count-badge">Read-only</span></div>
        <StudentDetails studentId={sample.id} name={sample.name} department={sample.department} marks={sample.marks.join(', ')} />
        <div className="code-note"><code>{'<StudentDetails studentId={...} name={...} department={...} marks={...} />'}</code></div>
      </section>

      <div className="two-column"><Counter /><MarksCalculator /></div>
      <StudentSearch students={students} />
      <footer>IRIS CAMPUS <span>·</span> WIPRO TALENTNEXT HANDS-ON LAB · DAY 12</footer>
    </main>
  );
}
