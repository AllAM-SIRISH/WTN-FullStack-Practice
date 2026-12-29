function StudentDetails({ students }) {
  const average = students.reduce((total, student) => total + student.cgpa, 0) / students.length;
  return (
    <section className="stats" aria-label="Student directory summary">
      <div className="stat"><span className="stat-icon purple">♙</span><div><strong>{students.length}</strong><span>Registered students</span></div></div>
      <div className="stat"><span className="stat-icon green">✓</span><div><strong>{students.filter(s => s.status === 'Active').length}</strong><span>Active students</span></div></div>
      <div className="stat"><span className="stat-icon blue">↗</span><div><strong>{average.toFixed(2)}</strong><span>Average CGPA</span></div></div>
    </section>
  );
}
export default StudentDetails;
