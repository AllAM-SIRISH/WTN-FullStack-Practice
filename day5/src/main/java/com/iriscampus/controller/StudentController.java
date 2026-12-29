package com.iriscampus.controller;
import com.iriscampus.model.Student;import com.iriscampus.service.StudentService;import com.iriscampus.exception.StudentNotFoundException;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/students") public class StudentController {
 private final StudentService service;public StudentController(StudentService s){service=s;}
 @PostMapping public ResponseEntity<Student> create(@RequestBody Student s){return ResponseEntity.status(HttpStatus.CREATED).body(service.createStudent(s));}
 @GetMapping("/{id}") public Student byId(@PathVariable Long id){return service.getStudentById(id);}
 @GetMapping public List<Student> all(){return service.getAllStudents();}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.deleteStudent(id);return ResponseEntity.noContent().build();}
}