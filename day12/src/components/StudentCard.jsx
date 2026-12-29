export default function StudentCard({ student }) {
  const total = student.marks.reduce((sum, mark) => sum + mark, 0);
  const average = total / student.marks.length;
  const result = student.marks.every(mark => mark >= 40) ? 'Pass' : 'Fail';

  return (
    <article className="student-card">
      <div className="student-top">
        <div className="avatar">{student.name.split(' ').map(part => part[0]).join('').slice(0, 2)}</div>
        <div><h3>{student.name}</h3><p>{student.id} · {student.department}</p></div>
        <span className={`result ${result.toLowerCase()}`}>{result}</span>
      </div>
      <div className="marks-row">
        {student.marks.map((mark, index) => <span key={index}>Subject {index + 1}: <b>{mark}</b></span>)}
      </div>
      <div className="score-summary"><span>Total <b>{total}/300</b></span><span>Average <b>{average.toFixed(1)}%</b></span></div>
    </article>
  );
}
