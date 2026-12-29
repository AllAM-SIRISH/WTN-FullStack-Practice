export default function StudentDetailsCard({ student, index }) {
  return (
    <article className="student-card">
      <div className="student-card-top"><div className="avatar">{student.name.split(' ').map(word => word[0]).join('').slice(0, 2).toUpperCase()}</div><div><h3>{student.name}</h3><p>{student.rollNumber}</p></div><span className="registered-number">#{index + 1}</span></div>
      <div className="student-info"><span>Email</span><strong>{student.email}</strong><span>Department</span><strong>{student.department}</strong><span>Gender</span><strong>{student.gender}</strong></div>
    </article>
  );
}
