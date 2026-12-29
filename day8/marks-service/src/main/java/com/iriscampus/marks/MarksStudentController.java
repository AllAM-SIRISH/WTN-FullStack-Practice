package com.iriscampus.marks;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/marks-with-students")
public class MarksStudentController {
 private final StudentClient studentClient;
 public MarksStudentController(StudentClient studentClient){this.studentClient=studentClient;}
 @GetMapping("/students") public List<Map<String,Object>> studentsFromStudentService(){return studentClient.getStudents();}
 @GetMapping("/students/{id}") public Map<String,Object> student(@PathVariable int id){return studentClient.getStudent(id);}
}
