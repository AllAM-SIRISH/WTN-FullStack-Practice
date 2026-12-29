import {Component,OnInit,inject} from '@angular/core';import {ActivatedRoute,RouterLink} from '@angular/router';import {StudentService} from '../services/student.service';import {Student} from '../models/student';
@Component({standalone:true,imports:[RouterLink],template:`<a class="back-link" routerLink="/students">← Back to students</a>
@if(loading){<div class="state"><div class="spinner"></div><h3>Loading student profile…</h3></div>}
@else if(error){<div class="state error"><h3>Student not found</h3><p>{{error}}</p><a class="button secondary" routerLink="/students">Return to directory</a></div>}
@else if(student){<section class="profile"><div class="profile-cover"></div><div class="profile-content"><div class="avatar large">{{initials(student.name)}}</div><div class="eyebrow">STUDENT PROFILE · ID {{student.id}}</div><h1>{{student.name}}</h1><p class="roll">{{student.rollNumber}}</p><div class="detail-grid"><div><label>Email address</label><strong>{{student.email}}</strong></div><div><label>Department</label><strong>{{student.department}}</strong></div><div><label>Academic year</label><strong>Year {{student.year}}</strong></div><div><label>Student ID</label><strong>#{{student.id}}</strong></div></div></div></section>}`})
export class StudentDetailsComponent implements OnInit {
 private readonly route=inject(ActivatedRoute);private readonly service=inject(StudentService);student?:Student;loading=true;error='';
 ngOnInit():void{const id=Number(this.route.snapshot.paramMap.get('id'));if(!Number.isInteger(id)||id<1){this.error='The student ID in the URL is invalid.';this.loading=false;return;}this.service.getStudentById(id).subscribe({next:data=>{this.student=data;this.loading=false;},error:err=>{this.error=err?.status===404?'No student exists with this ID.':'API connection failed. Please try again later.';this.loading=false;}});}
 initials(name:string):string{return name.split(' ').map(p=>p[0]).slice(0,2).join('').toUpperCase();}
}
