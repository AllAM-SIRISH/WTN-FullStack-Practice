package com.iriscampus.marks;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;
import java.util.List;

@FeignClient(name = "student-service")
public interface StudentClient {
 @GetMapping("/api/students")
 List<Map<String,Object>> getStudents();
 @GetMapping("/api/students/{id}")
 Map<String,Object> getStudent(@PathVariable("id") int id);
}
