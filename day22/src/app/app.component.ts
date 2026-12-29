import {Component,OnInit} from '@angular/core';import {CommonModule} from '@angular/common';import {FormsModule} from '@angular/forms';import {StudentService} from './services/student.service';import {Student} from './models/student';
@Component({selector:'app-root',standalone:true,imports:[CommonModule,FormsModule],templateUrl:'./app.component.html',styleUrl:'./app.component.css'})
export class AppComponent implements OnInit{
 students:Student[]=[];selected:Student|null=null;editingId:number|null=null;useApi=false;loading=false;error='';message='';search='';form:Omit<Student,'id'>={name:'',rollNo:'',department:'Computer Science',year:1,email:''};
 constructor(private studentService:StudentService){console.log('[DI] StudentService injected into AppComponent');}
 ngOnInit(){this.loadStudents();}
 loadStudents(){this.loading=true;this.error='';this.studentService.getStudents(this.useApi).subscribe({next:data=>{this.students=data;this.loading=false;},error:err=>{this.error='Unable to load students. Check the Spring Boot API and CORS settings.';this.loading=false;console.error(err);}});}
 get filtered(){return this.students.filter(s=>(s.name+' '+s.rollNo+' '+s.department).toLowerCase().includes(this.search.toLowerCase()));}
 edit(s:Student){this.editingId=s.id;this.form={name:s.name,rollNo:s.rollNo,department:s.department,year:s.year,email:s.email};this.message='Editing '+s.name;}
 clearForm(){this.editingId=null;this.form={name:'',rollNo:'',department:'Computer Science',year:1,email:''};}
 save(){if(!this.form.name.trim()||!this.form.rollNo.trim())return;const operation=this.editingId===null?this.studentService.addStudent(this.form,this.useApi):this.studentService.updateStudent(this.editingId,{...this.form,id:this.editingId},this.useApi);operation.subscribe({next:()=>{this.message=this.editingId===null?'Student added successfully.':'Student updated successfully.';this.clearForm();this.loadStudents();},error:err=>{this.error='Save failed. Verify the REST API endpoint.';console.error(err);}});}
 delete(s:Student){if(!confirm(`Delete ${s.name}?`))return;this.studentService.deleteStudent(s.id,this.useApi).subscribe({next:()=>{this.message='Student deleted.';this.loadStudents();},error:err=>{this.error='Delete failed. Verify the REST API endpoint.';console.error(err);}});}
 findById(){const id=Number(prompt('Enter student ID to retrieve:'));if(!id)return;this.studentService.getStudentById(id,this.useApi).subscribe({next:s=>{this.selected=s;this.message=`Retrieved ${s.name} (ID ${s.id})`;},error:err=>{this.error='Student ID not found or API request failed.';console.error(err);}});}
}
