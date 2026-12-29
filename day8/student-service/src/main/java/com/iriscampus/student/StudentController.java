package com.iriscampus.student;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/students")
public class StudentController {
 private final List<Map<String,Object>> data=List.of(Map.of("id",1,"name","Aarav","departmentId",1),Map.of("id",2,"name","Meera","departmentId",2));
 @GetMapping public List<Map<String,Object>> all(){return data;}
 @GetMapping("/{id}") public Map<String,Object> byId(@PathVariable int id){return data.stream().filter(x->x.get("id").equals(id)).findFirst().orElseThrow(()->new NoSuchElementException("Student "+id+" not found"));}
}
