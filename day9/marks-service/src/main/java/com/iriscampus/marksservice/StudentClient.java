package com.iriscampus.marksservice;
import org.springframework.cloud.openfeign.FeignClient;import org.springframework.web.bind.annotation.GetMapping;import org.springframework.web.bind.annotation.PathVariable;
@FeignClient(name="student-service") public interface StudentClient {
 @GetMapping("/api/students/{id}") String getStudent(@PathVariable("id") int id);
}