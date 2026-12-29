import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { StudentService } from './student.service';
import { Student } from './student.model';

@Component({
  standalone: true, selector: 'app-student-form', imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <section class="panel form-panel"><div class="panel-head"><div><h2>{{ editId ? 'Update Student' : 'Register Student' }}</h2><p>Enter student details below. All required fields must be valid.</p></div><a routerLink="/" class="secondary-btn">← Back to directory</a></div>
      <form [formGroup]="form" (ngSubmit)="submit()">
        <div class="form-grid">
          <label>Full Name *<input formControlName="name" placeholder="Student full name"><small *ngIf="bad('name')">Enter a name (minimum 2 characters).</small></label>
          <label>Roll Number *<input formControlName="rollNumber" placeholder="KL2027CS101"><small *ngIf="bad('rollNumber')">Roll number is required.</small></label>
          <label>Email Address *<input formControlName="email" type="email" placeholder="student@example.com"><small *ngIf="bad('email')">Enter a valid email address.</small></label>
          <label>Department *<select formControlName="department"><option value="">Select department</option><option>Computer Science</option><option>Information Technology</option><option>Electronics & Communication</option><option>Electrical Engineering</option><option>Mechanical Engineering</option><option>Business Administration</option></select><small *ngIf="bad('department')">Select a department.</small></label>
          <label>Academic Year *<select formControlName="year"><option [ngValue]="1">Year 1</option><option [ngValue]="2">Year 2</option><option [ngValue]="3">Year 3</option><option [ngValue]="4">Year 4</option></select></label>
          <label>Phone Number<input formControlName="phone" placeholder="10-digit phone number"></label>
        </div>
        <div class="form-actions"><a routerLink="/" class="secondary-btn">Cancel</a><button class="primary-btn" type="submit" [disabled]="saving">{{ saving ? 'Saving…' : (editId ? 'Save Changes' : 'Register Student') }}</button></div>
        <p class="error-state" *ngIf="error">{{ error }}</p>
      </form>
    </section>
  `
})
export class StudentFormComponent implements OnInit {
  editId?: number; saving = false; error = '';
  form = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    rollNumber: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    department: ['', Validators.required],
    year: [1, [Validators.required, Validators.min(1), Validators.max(4)]],
    phone: ['']
  });
  constructor(private fb: FormBuilder, private service: StudentService, private route: ActivatedRoute, private router: Router) {}
  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) { this.editId = Number(id); this.service.getById(this.editId).subscribe({ next: s => this.form.patchValue(s), error: () => this.error = 'Student record not found.' }); }
  }
  bad(field: string): boolean { const c = this.form.get(field); return !!c && c.invalid && (c.dirty || c.touched); }
  submit(): void {
    this.form.markAllAsTouched(); if (this.form.invalid || this.saving) return;
    this.saving = true; this.error = '';
    const student = this.form.getRawValue() as Student;
    const request = this.editId ? this.service.update(this.editId, student) : this.service.create(student);
    request.subscribe({ next: () => this.router.navigate(['/']), error: e => { this.error = e?.error?.message || 'Could not save student. Check duplicate roll number/email and backend connection.'; this.saving = false; } });
  }
}
