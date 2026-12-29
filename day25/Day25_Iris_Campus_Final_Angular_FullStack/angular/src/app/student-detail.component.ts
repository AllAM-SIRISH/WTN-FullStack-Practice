import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { StudentService } from './student.service';
import { Student } from './student.model';

@Component({
  standalone: true, selector: 'app-student-detail', imports: [CommonModule, RouterLink],
  template: `
    <section class="panel detail-panel"><div class="panel-head"><div><h2>Student Profile</h2><p>Individual academic record</p></div><a routerLink="/" class="secondary-btn">← Back</a></div>
      <p *ngIf="error" class="error-state">{{ error }}</p>
      <div *ngIf="student" class="profile-card"><div class="large-avatar">{{ student.name.charAt(0) }}</div><h2>{{ student.name }}</h2><p>{{ student.rollNumber }} · {{ student.department }}</p>
        <div class="detail-grid"><div><small>Email</small><strong>{{ student.email }}</strong></div><div><small>Academic Year</small><strong>Year {{ student.year }}</strong></div><div><small>Phone</small><strong>{{ student.phone || 'Not provided' }}</strong></div><div><small>Student ID</small><strong>#{{ student.id }}</strong></div></div>
        <a class="primary-btn" [routerLink]="['/students', student.id, 'edit']">Edit Student</a>
      </div>
    </section>
  `
})
export class StudentDetailComponent implements OnInit {
  student?: Student; error = '';
  constructor(private route: ActivatedRoute, private service: StudentService) {}
  ngOnInit(): void { const id = Number(this.route.snapshot.paramMap.get('id')); this.service.getById(id).subscribe({ next: s => this.student = s, error: () => this.error = 'Student not found or API unavailable.' }); }
}
