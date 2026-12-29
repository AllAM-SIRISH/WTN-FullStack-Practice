package com.iriscampus.marks;import org.springframework.web.bind.annotation.*;import java.util.*;import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
@RestController @RequestMapping("/api/marks") public class MarksController {private final MarkRepository repo;private final StudentClient students;private final CircuitBreakerFactory<?,?> cb;
public MarksController(MarkRepository repo,StudentClient students,CircuitBreakerFactory<?,?> cb){this.repo=repo;this.students=students;this.cb=cb;}
@GetMapping public List<Mark> all(){return repo.findAll();}@GetMapping("/student/{id}") public List<Mark> byStudent(@PathVariable Long id){return repo.findByStudentId(id);}
@PostMapping public Mark create(@RequestBody Mark m){return repo.save(m);}
@GetMapping("/student-info/{id}") public String studentInfo(@PathVariable Long id){return students.getStudent(id);}
@GetMapping("/course-check") public String courseCheck(){return cb.create("courseLookup").run(()->{try{var c=new java.net.URL("http://course-service/api/courses").openConnection();c.setConnectTimeout(1500);c.setReadTimeout(1500);return new String(c.getInputStream().readAllBytes());}catch(Exception e){throw new RuntimeException(e);}},ex->"Fallback: course service unavailable. Try again later.");}
}