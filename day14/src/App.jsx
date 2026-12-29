import { useState } from 'react';
import StudentRegistrationForm from './components/StudentRegistrationForm';
import StudentDetailsCard from './components/StudentDetailsCard';
import UncontrolledFormDemo from './components/UncontrolledFormDemo';

export default function App() {
  const [registeredStudents, setRegisteredStudents] = useState([]);
  function registerStudent(student) {
    setRegisteredStudents(current => [student, ...current]);
  }

  return (
    <main className="app-shell">
      <header className="hero">
        <div className="brand"><div className="brand-mark">I</div><span>Iris Campus <small>Student Management</small></span></div>
        <div className="hero-copy"><p className="eyebrow">DAY 14 · REACT LAB</p><h1>Forms & <span>Composable Components</span></h1><p>Build a reusable student registration form, validate user input, and display submitted records.</p></div>
        <div className="hero-stats"><div><strong>5</strong><span>Registration fields</span></div><div><strong>Reusable</strong><span>Form field component</span></div><div><strong>{registeredStudents.length}</strong><span>Registered students</span></div></div>
      </header>

      <section className="panel">
        <div className="panel-heading"><div><p className="eyebrow">Exercise 1 · Controlled form</p><h2>Student Registration</h2><p className="subheading">Enter student information. Required fields and formats are checked before submission.</p></div><span className="count-badge">Validated</span></div>
        <StudentRegistrationForm onRegister={registerStudent} />
      </section>

      <UncontrolledFormDemo />

      <section className="panel">
        <div className="panel-heading"><div><p className="eyebrow">Exercise · Submitted data</p><h2>Registered Students</h2><p className="subheading">Registration results are displayed as reusable student detail cards.</p></div><span className="count-badge">{registeredStudents.length} total</span></div>
        {registeredStudents.length ? <div className="student-grid">{registeredStudents.map((student, index) => <StudentDetailsCard key={`${student.rollNumber}-${index}`} student={student} index={index} />)}</div> : <div className="empty-state"><div className="empty-icon">＋</div><strong>No students registered yet</strong><p>Complete the registration form above and submit to see a student card here.</p></div>}
      </section>
      <footer>IRIS CAMPUS <span>·</span> WIPRO TALENTNEXT HANDS-ON LAB · DAY 14</footer>
    </main>
  );
}
