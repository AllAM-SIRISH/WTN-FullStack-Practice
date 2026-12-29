package com.iriscampus.monolith;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ManagementController {
    private final List<Map<String,Object>> students = List.of(
        Map.of("id",1,"name","Aarav","departmentId",1),
        Map.of("id",2,"name","Meera","departmentId",2));
    private final List<Map<String,Object>> courses = List.of(
        Map.of("id",101,"title","Java Programming","studentIds",List.of(1,2)),
        Map.of("id",102,"title","Database Systems","studentIds",List.of(1)));
    private final List<Map<String,Object>> marks = List.of(
        Map.of("studentId",1,"courseId",101,"score",88),
        Map.of("studentId",2,"courseId",101,"score",92),
        Map.of("studentId",1,"courseId",102,"score",85));
    private final List<Map<String,Object>> departments = List.of(
        Map.of("id",1,"name","Computer Science"),
        Map.of("id",2,"name","Artificial Intelligence"));

    @GetMapping("/students") public List<Map<String,Object>> students(){ return students; }
    @GetMapping("/students/{id}") public Map<String,Object> student(@PathVariable int id){
        return students.stream().filter(s -> s.get("id").equals(id)).findFirst()
          .orElseThrow(() -> new NoSuchElementException("Student "+id+" not found"));
    }
    @GetMapping("/courses") public List<Map<String,Object>> courses(){ return courses; }
    @GetMapping("/marks") public List<Map<String,Object>> marks(){ return marks; }
    @GetMapping("/departments") public List<Map<String,Object>> departments(){ return departments; }
    @GetMapping("/departments/{id}/students") public List<Map<String,Object>> departmentStudents(@PathVariable int id){
        return students.stream().filter(s -> s.get("departmentId").equals(id)).toList();
    }
}
