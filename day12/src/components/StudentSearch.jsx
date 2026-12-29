import { useState } from 'react';
import StudentCard from './StudentCard';

export default function StudentSearch({ students }) {
  const [searchTerm, setSearchTerm] = useState('');
  const filtered = students.filter(student =>
    `${student.id} ${student.name} ${student.department}`.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <section className="panel">
      <div className="panel-heading"><div><p className="eyebrow">Search with state</p><h2>Find a Student</h2></div><span className="count-badge">{filtered.length} found</span></div>
      <input className="search-input" value={searchTerm} onChange={e => setSearchTerm(e.target.value)} placeholder="Search by ID, name, or department…" />
      {filtered.length ? <div className="student-grid">{filtered.map(student => <StudentCard key={student.id} student={student} />)}</div> : <div className="empty-state">No students found. Try another name, ID, or department.</div>}
    </section>
  );
}
