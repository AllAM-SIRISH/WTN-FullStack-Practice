import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';\nimport { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { StudentService } from './student.service';
import { Student } from './student.model';

@Component({
  standalone: true, selector: 'app-dashboard', imports: [CommonModule, RouterLink, FormsModule],
  template: `
    <section class="stats">
      <article class="stat-card"><div class="stat-label">TOTAL STUDENTS <span class="stat-icon violet">♙</span></div><div class="stat-value">{{ students.length }}</div><div class="stat-foot">Registered in campus</div></article>
      <article class="stat-card"><div class="stat-label">DEPARTMENTS <span class="stat-icon blue">▤</span></div><div class="stat-value">{{ departments }}</div><div class="stat-foot">Academic departments</div></article>
      <article class="stat-card"><div class="stat-label">FINAL YEAR <span class="stat-icon green">✦</span></div><div class="stat-value">{{ finalYear }}</div><div class="stat-foot">4th year students</div></article>
    </section>
    <section class="panel">
      <div class="panel-head"><div><h2>Student Directory</h2><p>Manage student profiles and academic records</p></div><a class="primary-btn" routerLink="/students/new">＋ Add Student</a></div>
      <div class="toolbar"><input aria-label="Search students" placeholder="Search name, roll number or department..." [(ngModel)]="search" (input)="filter()" /><span class="count">{{ filtered.length }} records</span></div>
      <div *ngIf="loading" class="state">Loading student records…</div>
      <div *ngIf="error" class="error-state">{{ error }} <button class="text-btn" (click)="load()">Retry</button></div>
      <div *ngIf="!loading && !error && filtered.length === 0" class="state">No students found. Add a student to get started.</div>
      <div class="table-wrap" *ngIf="!loading && filtered.length">
        <table><thead><tr><th>STUDENT</th><th>ROLL NUMBER</th><th>DEPARTMENT</th><th>YEAR</th><th>EMAIL</th><th>ACTIONS</th></tr></thead>
        <tbody><tr *ngFor="let s of filtered"><td><div class="student-cell"><div class="student-avatar">{{ initials(s.name) }}</div><strong>{{ s.name }}</strong></div></td><td>{{ s.rollNumber }}</td><td>{{ s.department }}</td><td><span class="year-pill">Year {{ s.year }}</span></td><td>{{ s.email }}</td><td><div class="actions"><a [routerLink]="['/students', s.id]">View</a><a [routerLink]="['/students', s.id, 'edit']">Edit</a><button class="delete-btn" (click)="remove(s)">Delete</button></div></td></tr></tbody>
        </table>
      </div>
    </section>
  `
})
export class DashboardComponent implements OnInit {
  students: Student[] = []; filtered: Student[] = []; search = ''; loading = false; error = '';
  constructor(private service: StudentService) {}
  ngOnInit(): void { this.load(); }
  load(): void { this.loading = true; this.error = ''; this.service.getAll().subscribe({
    next: data => { this.students = data; this.filter(); this.loading = false; },
    error: () => { this.error = 'Unable to load students. Check that the Spring Boot API and MySQL are running.'; this.loading = false; }
  }); }
  filter(): void { const q = this.search.toLowerCase(); this.filtered = this.students.filter(s => [s.name,s.rollNumber,s.department,s.email].some(v => v.toLowerCase().includes(q))); }
  get departments(): number { return new Set(this.students.map(s => s.department)).size; }
  get finalYear(): number { return this.students.filter(s => s.year === 4).length; }
  initials(name: string): string { return name.split(' ').map(x => x[0]).join('').slice(0,2).toUpperCase(); }
  remove(s: Student): void { if (s.id && confirm(`Delete ${s.name} from the student records?`)) this.service.delete(s.id).subscribe({ next: () => this.load(), error: () => alert('Delete failed. Please try again.') }); }
}
