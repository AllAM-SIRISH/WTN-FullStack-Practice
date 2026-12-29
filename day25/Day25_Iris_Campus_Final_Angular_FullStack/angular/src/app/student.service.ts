import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Student } from './student.model';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private readonly api = 'http://localhost:8080/api/students';
  constructor(private http: HttpClient) {}
  getAll(): Observable<Student[]> { return this.http.get<Student[]>(this.api); }
  getById(id: number): Observable<Student> { return this.http.get<Student>(`${this.api}/${id}`); }
  create(student: Student): Observable<Student> { return this.http.post<Student>(this.api, student); }
  update(id: number, student: Student): Observable<Student> { return this.http.put<Student>(`${this.api}/${id}`, student); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.api}/${id}`); }
}
