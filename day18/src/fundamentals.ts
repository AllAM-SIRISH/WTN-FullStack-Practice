import type { Student } from './student';

export function getGrade(score: number): string {
  if (score >= 90) return 'A+';
  if (score >= 80) return 'A';
  if (score >= 70) return 'B';
  if (score >= 60) return 'C';
  return 'D';
}

export function isPassing(score: number): boolean {
  return score >= 40;
}

export function calculateAverage(values: number[]): number {
  if (values.length === 0) return 0;
  let total = 0;
  for (let index = 0; index < values.length; index++) {
    total += values[index];
  }
  return total / values.length;
}

export function filterByDepartment(students: Student[], department: string): Student[] {
  return students.filter(student => student.department.toLowerCase() === department.toLowerCase());
}

export function formatStudent(student: Student): string {
  return `ID: ${student.id} | Name: ${student.name} | Department: ${student.department} | Average: ${student.getAverage().toFixed(1)}`;
}
