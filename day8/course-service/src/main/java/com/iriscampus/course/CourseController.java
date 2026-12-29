package com.iriscampus.course;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/courses")
public class CourseController {
 private final List<Map<String,Object>> data=List.of(Map.of("id",101,"title","Java Programming","studentIds",List.of(1,2)),Map.of("id",102,"title","Database Systems","studentIds",List.of(1)));
 @GetMapping public List<Map<String,Object>> all(){return data;}
 @GetMapping("/{id}") public Map<String,Object> byId(@PathVariable int id){return data.stream().filter(x->x.get("id").equals(id)).findFirst().orElseThrow(()->new NoSuchElementException("Course "+id+" not found"));}
}
