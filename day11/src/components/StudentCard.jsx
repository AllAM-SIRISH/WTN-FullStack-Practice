function StudentCard({ student }) {
  const initials = student.name.split(' ').map(part => part[0]).slice(0, 2).join('');
  return (
    <article className="student-card">
      <div className="card-top">
        <div className="avatar">{initials}</div>
        <span className="status"><span className="online-dot"></span>{student.status}</span>
      </div>
      <h3>{student.name}</h3>
      <p className="student-id">{student.id}</p>
      <div className="card-divider"></div>
      <div className="student-meta">
        <span className="meta-label">Department</span>
        <span className="meta-value">{student.department}</span>
      </div>
      <div className="student-meta">
        <span className="meta-label">Academic year</span>
        <span className="meta-value">{student.year}</span>
      </div>
      <div className="student-meta">
        <span className="meta-label">CGPA</span>
        <span className="cgpa">{student.cgpa.toFixed(1)} <small>/ 10</small></span>
      </div>
      <a className="email-link" href={`mailto:${student.email}`}>✉ {student.email}</a>
    </article>
  );
}
export default StudentCard;
