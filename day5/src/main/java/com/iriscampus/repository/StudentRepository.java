package com.iriscampus.repository;
import com.iriscampus.model.Student;import java.util.*;
public interface StudentRepository {
 Student save(Student student);Optional<Student> findById(Long id);List<Student> findAll();void deleteById(Long id);
}