export interface StudentRecord {
  id: number;
  name: string;
  department: string;
  marks: number[];
  specialisation?: string;
}

export interface Reportable {
  toRecord(): StudentRecord;
  getAverage(): number;
}

export class Student implements Reportable {
  constructor(
    public id: number,
    public name: string,
    public department: string,
    public marks: number[]
  ) {}

  getAverage(): number {
    if (this.marks.length === 0) return 0;
    return this.marks.reduce((sum, mark) => sum + mark, 0) / this.marks.length;
  }

  getGrade(): string {
    const average = this.getAverage();
    if (average >= 90) return 'A+';
    if (average >= 80) return 'A';
    if (average >= 70) return 'B';
    if (average >= 60) return 'C';
    return 'D';
  }

  toRecord(): StudentRecord {
    return { id: this.id, name: this.name, department: this.department, marks: [...this.marks] };
  }

  describe(): string {
    return `${this.name} (${this.id}) - ${this.department} - Grade ${this.getGrade()}`;
  }
}

export class HonoursStudent extends Student {
  constructor(
    id: number,
    name: string,
    department: string,
    marks: number[],
    public specialisation: string
  ) {
    super(id, name, department, marks);
  }

  override describe(): string {
    return `${super.describe()} - Honours: ${this.specialisation}`;
  }

  override toRecord(): StudentRecord {
    return { ...super.toRecord(), specialisation: this.specialisation };
  }
}
