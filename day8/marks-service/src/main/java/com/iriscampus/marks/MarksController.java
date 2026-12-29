package com.iriscampus.marks;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/marks")
public class MarksController {
 private final List<Map<String,Object>> data=List.of(Map.of("studentId",1,"courseId",101,"score",88),Map.of("studentId",2,"courseId",101,"score",92),Map.of("studentId",1,"courseId",102,"score",85));
 @GetMapping public List<Map<String,Object>> all(){return data;}
 @GetMapping("/student/{studentId}") public List<Map<String,Object>> byStudent(@PathVariable int studentId){return data.stream().filter(x->x.get("studentId").equals(studentId)).toList();}
}
