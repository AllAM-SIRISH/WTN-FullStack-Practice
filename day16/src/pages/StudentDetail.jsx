import { Link, useParams } from 'react-router-dom';

const students = {
  STU101: { name: 'Aarav Mehta', department: 'Computer Science', year: '2nd Year', email: 'aarav.mehta@iris-campus.edu', status: 'Active', initials: 'AM' },
  STU102: { name: 'Diya Reddy', department: 'Information Technology', year: '3rd Year', email: 'diya.reddy@iris-campus.edu', status: 'Active', initials: 'DR' },
  STU103: { name: 'Kabir Shah', department: 'Artificial Intelligence', year: '1st Year', email: 'kabir.shah@iris-campus.edu', status: 'Active', initials: 'KS' },
  STU104: { name: 'Ananya Rao', department: 'Computer Science', year: '4th Year', email: 'ananya.rao@iris-campus.edu', status: 'Active', initials: 'AR' }
};

export default function StudentDetail() {
  const { studentId } = useParams();
  const student = students[studentId?.toUpperCase()];
  if (!student) return <div className="detail-card"><span className="eyebrow">PROFILE NOT FOUND</span><h2>We couldn't find that student.</h2><p>Check the student ID and try again.</p><Link className="btn btn-primary" to="/students">Back to directory</Link></div>;
  return <div className="detail-card"><Link className="back-link" to="/students">← Back to directory</Link><div className="detail-hero"><div className="avatar lavender avatar-large">{student.initials}</div><div><span className="eyebrow">STUDENT PROFILE · {studentId.toUpperCase()}</span><h2>{student.name}</h2><p>{student.department}</p></div><span className="status-pill">{student.status}</span></div><div className="detail-fields"><div><label>Student ID</label><strong>{studentId.toUpperCase()}</strong></div><div><label>Academic year</label><strong>{student.year}</strong></div><div><label>Department</label><strong>{student.department}</strong></div><div><label>Campus email</label><strong>{student.email}</strong></div></div></div>;
}