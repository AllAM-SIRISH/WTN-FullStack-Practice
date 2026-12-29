import { Link, Outlet } from 'react-router-dom';

const students = [
  { id: 'STU101', name: 'Aarav Mehta', department: 'Computer Science', year: '2nd Year', initials: 'AM', color: 'lavender' },
  { id: 'STU102', name: 'Diya Reddy', department: 'Information Technology', year: '3rd Year', initials: 'DR', color: 'mint' },
  { id: 'STU103', name: 'Kabir Shah', department: 'Artificial Intelligence', year: '1st Year', initials: 'KS', color: 'peach' },
  { id: 'STU104', name: 'Ananya Rao', department: 'Computer Science', year: '4th Year', initials: 'AR', color: 'blue' }
];

export default function Students() {
  return <section><div className="section-heading"><div><span className="eyebrow">CAMPUS COMMUNITY</span><h1>Student directory</h1><p>Meet our students and open a profile using its student ID.</p></div><span className="count-chip">04 profiles</span></div>
    <div className="student-grid">{students.map(s => <article className="student-card" key={s.id}><div className={`avatar ${s.color}`}>{s.initials}</div><div className="student-info"><h3>{s.name}</h3><p>{s.department}</p><div className="student-meta"><span>{s.id}</span><span>{s.year}</span></div><Link className="text-link" to={s.id}>View profile <span>→</span></Link></div></article>)}</div>
    <div className="nested-outlet"><Outlet /></div>
  </section>;
}