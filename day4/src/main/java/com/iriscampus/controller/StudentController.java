package com.iriscampus.controller;
import com.iriscampus.model.Student;import com.iriscampus.service.StudentService;
import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/students")
public class StudentController {
 private final StudentService service;public StudentController(StudentService s){service=s;}
 @GetMapping public List<Student> all(){return service.findAll();}
 @GetMapping("/{id}") public Student byId(@PathVariable Long id){return service.findById(id);}
 @PostMapping public Student create(@Valid @RequestBody Student student){return service.create(student);}
 @PutMapping("/{id}") public Student update(@PathVariable Long id,@Valid @RequestBody Student student){return service.update(id,student);}
 @DeleteMapping("/{id}") public Map<String,String> delete(@PathVariable Long id){service.delete(id);return Map.of("message","Student deleted successfully");}
}