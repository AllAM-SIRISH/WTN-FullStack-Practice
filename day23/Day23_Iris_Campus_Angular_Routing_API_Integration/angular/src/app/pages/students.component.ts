import {Component,OnInit,inject} from '@angular/core';import {RouterLink} from '@angular/router';import {StudentService} from '../services/student.service';import {Student} from '../models/student';
@Component({standalone:true,imports:[RouterLink],template:`<section class="page-head"><div><div class="eyebrow">DIRECTORY</div><h1>Students</h1><p>All registered students, fetched from the campus API.</p></div><a class="button primary" routerLink="/add-student">+ Add student</a></section>
@if(loading){<div class="state"><div class="spinner"></div><h3>Loading students…</h3><p>Connecting to Iris Campus API</p></div>}
@else if(error){<div class="state error"><h3>Couldn’t load students</h3><p>{{error}}</p><button class="button secondary" (click)="load()">Try again</button></div>}
@else if(students.length===0){<div class="state"><h3>No students yet</h3><p>Add the first student to get started.</p><a class="button primary" routerLink="/add-student">Add student</a></div>}
@else{<div class="list-meta"><span>{{students.length}} student records</span><span>Click a card to view details ↗</span></div><section class="student-grid">@for(student of students;track student.id){<a class="student-card" [routerLink]="['/students',student.id]"><div class="avatar">{{initials(student.name)}}</div><div class="student-info"><h3>{{student.name}}</h3><p>{{student.rollNumber}}</p><div class="tags"><span>{{student.department}}</span><span>Year {{student.year}}</span></div></div><span class="arrow">↗</span></a>}</section>}`})
export class StudentsComponent implements OnInit {
 private readonly service=inject(StudentService);students:Student[]=[];loading=true;error='';
 ngOnInit():void{this.load();}
 load():void{this.loading=true;this.error='';this.service.getStudents().subscribe({next:data=>{this.students=data;this.loading=false;},error:err=>{this.error=err?.error?.message||'Please check that Spring Boot and MySQL are running.';this.loading=false;}});}
 initials(name:string):string{return name.split(' ').map(p=>p[0]).slice(0,2).join('').toUpperCase();}
}
