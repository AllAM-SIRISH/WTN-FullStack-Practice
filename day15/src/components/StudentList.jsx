function StudentList({ students }) {
  return (
    <div className="data-list">
      {students.map(student => (
        <article className="data-row" key={student.id}>
          <div className="initials">{student.name.split(' ').map(part => part[0]).join('')}</div>
          <div className="row-main"><strong>{student.name}</strong><small>{student.id} · {student.department} · {student.year}</small></div>
          <span className="score-chip">{student.cgpa.toFixed(1)} CGPA</span>
        </article>
      ))}
    </div>
  );
}
export default StudentList;
