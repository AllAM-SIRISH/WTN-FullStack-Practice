package com.iriscampus.student;
import org.springframework.web.bind.annotation.*;import java.util.*;import io.swagger.v3.oas.annotations.Operation;
@RestController @RequestMapping("/api/students") public class StudentController {
 private final StudentService service;public StudentController(StudentService service){this.service=service;}
 @GetMapping @Operation(summary="List students") public List<Student> all(){return service.all();}
 @GetMapping("/{id}") @Operation(summary="Get student by ID") public Student get(@PathVariable Long id){return service.get(id);}
 @PostMapping @Operation(summary="Create student and publish registration event") public Student create(@RequestBody Student s){return service.create(s);}
 @PutMapping("/{id}") public Student update(@PathVariable Long id,@RequestBody Student s){return service.update(id,s);}
 @DeleteMapping("/{id}") public Map<String,String> delete(@PathVariable Long id){service.delete(id);return Map.of("message","Student deleted");}
}