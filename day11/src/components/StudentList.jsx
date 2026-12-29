import StudentCard from './StudentCard.jsx';

function StudentList({ students }) {
  return (
    <section id="students">
      <div className="section-heading">
        <div><p className="eyebrow">DIRECTORY</p><h2>Our Students</h2><p className="section-copy">Meet the learners making our campus community thrive.</p></div>
        <span className="count-badge">{students.length} records</span>
      </div>
      <div className="student-grid">
        {students.map(student => <StudentCard key={student.id} student={student} />)}
      </div>
    </section>
  );
}
export default StudentList;
