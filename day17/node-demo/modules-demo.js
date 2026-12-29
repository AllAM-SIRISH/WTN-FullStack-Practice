// ES modules: export/import reusable code.
export function formatStudent(student) {
  return `${student.id} | ${student.name} | ${student.department}`;
}
if (import.meta.url === `file://${process.argv[1]}`) {
  console.log(formatStudent({ id: 101, name: 'Aarav Mehta', department: 'Computer Science' }));
}
