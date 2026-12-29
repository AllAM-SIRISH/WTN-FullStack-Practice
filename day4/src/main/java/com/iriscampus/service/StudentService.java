package com.iriscampus.service;
import com.iriscampus.model.Student;import com.iriscampus.exception.*;
import org.springframework.stereotype.Service;import java.util.*;
@Service public class StudentService {
 private final Map<Long,Student> students=new LinkedHashMap<>();private long nextId=1;
 public List<Student> findAll(){return new ArrayList<>(students.values());}
 public Student findById(Long id){Student s=students.get(id);if(s==null)throw new StudentNotFoundException(id);return s;}
 public Student create(Student s){
  if(students.values().stream().anyMatch(x->x.getEmail().equalsIgnoreCase(s.getEmail())))throw new DuplicateStudentException(s.getEmail());
  if(s.getMarks()<0||s.getMarks()>100)throw new InvalidMarksException(s.getMarks());
  s.setId(nextId++);students.put(s.getId(),s);return s;
 }
 public Student update(Long id,Student incoming){
  Student old=findById(id);
  if(students.values().stream().anyMatch(x->!x.getId().equals(id)&&x.getEmail().equalsIgnoreCase(incoming.getEmail())))throw new DuplicateStudentException(incoming.getEmail());
  if(incoming.getMarks()<0||incoming.getMarks()>100)throw new InvalidMarksException(incoming.getMarks());
  incoming.setId(id);students.put(id,incoming);return incoming;
 }
 public void delete(Long id){findById(id);students.remove(id);}
}