package com.iriscampus.studentservice;
import org.springframework.web.bind.annotation.*;import org.springframework.kafka.core.KafkaTemplate;import java.util.concurrent.ConcurrentHashMap;import java.util.*;
@RestController @RequestMapping("/api/students")
public class StudentController {
 private final Map<Integer,Student> students=new ConcurrentHashMap<>(); private final KafkaTemplate<String,Object> kafka;
 public StudentController(KafkaTemplate<String,Object> kafka){this.kafka=kafka;students.put(101,new Student(101,"Asha","CSE"));}
 @GetMapping public Collection<Student> all(){return students.values();}
 @GetMapping("/{id}") public Student one(@PathVariable int id){return Optional.ofNullable(students.get(id)).orElseThrow();}
 @PostMapping public Student create(@RequestBody Student s){students.put(s.id(),s);kafka.send("student-events",String.valueOf(s.id()),new StudentRegisteredEvent(s.id(),s.name(),s.department()));return s;}
}