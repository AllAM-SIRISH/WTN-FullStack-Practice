package com.iriscampus.marksservice;
import org.springframework.web.bind.annotation.*;import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
@RestController @RequestMapping("/api/marks") public class MarksController {
 private final StudentClient studentClient; private final CircuitBreakerFactory<?,?> cb;
 public MarksController(StudentClient studentClient,CircuitBreakerFactory<?,?> cb){this.studentClient=studentClient;this.cb=cb;}
 @GetMapping("/student/{id}") public String student(@PathVariable int id){return "Student details from Feign: "+studentClient.getStudent(id);}
 @GetMapping("/course-status") public String courseStatus(){return cb.create("courseCircuit").run(
  () -> { try { java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL("http://course-service/api/courses/health").openConnection(); c.setConnectTimeout(2000);c.setReadTimeout(2000); return new String(c.getInputStream().readAllBytes()); } catch(Exception e){throw new RuntimeException(e);} },
  ex -> "Fallback: Course Service is unavailable; marks workflow can continue.");}
}