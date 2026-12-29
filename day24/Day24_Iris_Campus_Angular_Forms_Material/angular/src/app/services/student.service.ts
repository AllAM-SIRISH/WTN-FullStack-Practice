import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Student, StudentCreate } from '../models/student';
@Injectable({providedIn:'root'})
export class StudentService {
 private readonly http=inject(HttpClient); private readonly apiUrl='http://localhost:8080/api/students';
 getStudents():Observable<Student[]>{return this.http.get<Student[]>(this.apiUrl);}
 getStudentById(id:number):Observable<Student>{return this.http.get<Student>(`${this.apiUrl}/${id}`);}
 addStudent(student:StudentCreate):Observable<Student>{return this.http.post<Student>(this.apiUrl,student);}
 deleteStudent(id:number):Observable<void>{return this.http.delete<void>(`${this.apiUrl}/${id}`);}
}
