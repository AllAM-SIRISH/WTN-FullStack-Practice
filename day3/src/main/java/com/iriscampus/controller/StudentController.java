package com.iriscampus.controller;
import com.iriscampus.entity.Student; import com.iriscampus.repository.StudentRepository; import org.springframework.web.bind.annotation.*; import org.springframework.data.domain.*; import java.util.*;
@RestController @RequestMapping("/api/students") public class StudentController {
private final StudentRepository repo; public StudentController(StudentRepository r){repo=r;}
@PostMapping public Student create(@RequestBody Student s){return repo.save(s);}
@GetMapping public Page<Student> page(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="5") int size,@RequestParam(defaultValue="studentName") String sortBy,@RequestParam(defaultValue="asc") String direction){Sort sort=direction.equalsIgnoreCase("desc")?Sort.by(sortBy).descending():Sort.by(sortBy).ascending();return repo.findAll(PageRequest.of(page,size,sort));}
@GetMapping("/{id}") public Student find(@PathVariable Long id){return repo.findById(id).orElseThrow();}
@GetMapping("/department/{name}") public Page<Student> byDepartment(@PathVariable String name,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="5") int size){return repo.findByDepartmentNameIgnoreCase(name,PageRequest.of(page,size,Sort.by("studentName")));}
@GetMapping("/sorted/name") public List<Student> sortedName(){return repo.findAllByOrderByStudentNameAsc();}
@GetMapping("/sorted/marks") public List<Student> sortedMarks(){return repo.findAllByOrderByMarksDesc();}
@GetMapping("/jpql/min-marks/{minimum}") public List<Student> minMarks(@PathVariable double minimum){return repo.findStudentsWithMinimumMarks(minimum);}
@GetMapping("/jpql/department/{name}") public List<Student> jpqlDepartment(@PathVariable String name){return repo.findByDepartmentEntityName(name);}
@GetMapping("/jpql/course/{code}") public List<Student> byCourse(@PathVariable String code){return repo.findStudentsEnrolledInCourse(code);}
}