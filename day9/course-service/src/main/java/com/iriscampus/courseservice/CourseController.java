package com.iriscampus.courseservice;
import org.springframework.web.bind.annotation.*;import java.util.concurrent.atomic.AtomicBoolean;
@RestController @RequestMapping("/api/courses") public class CourseController {
 private final AtomicBoolean fail=new AtomicBoolean(false);
 @GetMapping("/health") public String health(){if(fail.get())throw new IllegalStateException("Simulated Course Service failure");return "Course Service is healthy";}
 @GetMapping("/fail") public String simulate(){fail.set(true);return "Failure mode enabled; next health call fails";}
 @PostMapping("/reset") public String reset(){fail.set(false);return "Course Service restored";}
}