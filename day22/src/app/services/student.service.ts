import {Injectable} from '@angular/core';import {HttpClient} from '@angular/common/http';import {Observable,of} from 'rxjs';import {Student} from '../models/student';
@Injectable({providedIn:'root'})
export class StudentService{
 private readonly apiUrl='http://localhost:8080/api/students';
 private localStudents:Student[]=[
 {id:101,name:'Aarav Sharma',rollNo:'IC2026-1042',department:'Computer Science',year:3,email:'aarav@iris.edu'},
 {id:102,name:'Meera Reddy',rollNo:'IC2026-1088',department:'Artificial Intelligence',year:2,email:'meera@iris.edu'},
 {id:103,name:'Rohan Kumar',rollNo:'IC2026-1124',department:'Electronics',year:4,email:'rohan@iris.edu'},
 {id:104,name:'Ananya Das',rollNo:'IC2026-1191',department:'Information Technology',year:1,email:'ananya@iris.edu'}];
 constructor(private http:HttpClient){console.log('[DI] StudentService instance created by Angular');}
 getStudents(useApi=false):Observable<Student[]>{return useApi?this.http.get<Student[]>(this.apiUrl):of([...this.localStudents]);}
 getStudentById(id:number,useApi=false):Observable<Student>{return useApi?this.http.get<Student>(`${this.apiUrl}/${id}`):of(this.localStudents.find(s=>s.id===id)!);}
 addStudent(student:Omit<Student,'id'>,useApi=false):Observable<Student>{if(useApi)return this.http.post<Student>(this.apiUrl,student);const created={...student,id:Math.max(100,...this.localStudents.map(s=>s.id))+1};this.localStudents=[created,...this.localStudents];return of(created);}
 updateStudent(id:number,student:Student,useApi=false):Observable<Student>{if(useApi)return this.http.put<Student>(`${this.apiUrl}/${id}`,student);this.localStudents=this.localStudents.map(s=>s.id===id?{...student,id}:s);return of({...student,id});}
 deleteStudent(id:number,useApi=false):Observable<void>{if(useApi)return this.http.delete<void>(`${this.apiUrl}/${id}`);this.localStudents=this.localStudents.filter(s=>s.id!==id);return of(void 0);}
}
