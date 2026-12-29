package com.iriscampus.student;
import org.springframework.stereotype.Service;import org.springframework.kafka.core.KafkaTemplate;import java.util.*;
@Service public class StudentService {
 private final StudentRepository repo;private final KafkaTemplate<String,Object> kafka;
 public StudentService(StudentRepository repo,KafkaTemplate<String,Object> kafka){this.repo=repo;this.kafka=kafka;}
 public List<Student> all(){return repo.findAll();} public Student get(Long id){return repo.findById(id).orElseThrow(()->new NoSuchElementException("Student not found: "+id));}
 public Student create(Student s){Student saved=repo.save(s);kafka.send("student-events",String.valueOf(saved.getId()),new StudentRegisteredEvent(saved.getId(),saved.getName(),saved.getDepartment(),saved.getEmail()));return saved;}
 public Student update(Long id,Student s){Student old=get(id);old.setName(s.getName());old.setDepartment(s.getDepartment());old.setEmail(s.getEmail());return repo.save(old);}
 public void delete(Long id){repo.delete(get(id));}
}