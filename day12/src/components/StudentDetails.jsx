export default function StudentDetails({ studentId, name, department, marks }) {
  return (
    <div className="props-demo">
      <div><small>Student ID</small><strong>{studentId}</strong></div>
      <div><small>Name</small><strong>{name}</strong></div>
      <div><small>Department</small><strong>{department}</strong></div>
      <div><small>Marks</small><strong>{marks}</strong></div>
    </div>
  );
}
