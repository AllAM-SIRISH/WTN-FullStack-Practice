package com.iriscampus.service;
import com.iriscampus.model.Student;import com.iriscampus.repository.StudentRepository;import com.iriscampus.exception.StudentNotFoundException;
import org.springframework.stereotype.Service;import java.util.*;
@Service public class StudentService {
 private final StudentRepository repository;
 public StudentService(StudentRepository repository){this.repository=repository;}
 public Student createStudent(Student student){return repository.save(student);}
 public Student getStudentById(Long id){return repository.findById(id).orElseThrow(()->new StudentNotFoundException(id));}
 public List<Student> getAllStudents(){return repository.findAll();}
 public void deleteStudent(Long id){if(repository.findById(id).isEmpty())throw new StudentNotFoundException(id);repository.deleteById(id);}
}