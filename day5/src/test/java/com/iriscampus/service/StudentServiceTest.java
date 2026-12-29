package com.iriscampus.service;
import com.iriscampus.model.Student;import com.iriscampus.repository.StudentRepository;import com.iriscampus.exception.StudentNotFoundException;
import org.junit.jupiter.api.*;import org.junit.jupiter.api.extension.ExtendWith;import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
 @Mock StudentRepository repository;
 @InjectMocks StudentService service;
 @Test void createStudentReturnsSavedStudent(){
  Student input=new Student(null,"Ananya Rao","ananya@example.com",91.5);
  Student saved=new Student(1L,"Ananya Rao","ananya@example.com",91.5);
  when(repository.save(input)).thenReturn(saved);
  Student result=service.createStudent(input);
  assertEquals(1L,result.getId());assertEquals("Ananya Rao",result.getStudentName());
  verify(repository).save(input);
 }
 @Test void getStudentByIdReturnsStudent(){
  Student student=new Student(2L,"Ravi Kumar","ravi@example.com",85.0);
  when(repository.findById(2L)).thenReturn(Optional.of(student));
  assertEquals("Ravi Kumar",service.getStudentById(2L).getStudentName());
  verify(repository).findById(2L);
 }
 @Test void getStudentByIdThrowsWhenMissing(){
  when(repository.findById(99L)).thenReturn(Optional.empty());
  assertThrows(StudentNotFoundException.class,()->service.getStudentById(99L));
  verify(repository).findById(99L);
 }
 @Test void deleteStudentDeletesExistingRecord(){
  when(repository.findById(3L)).thenReturn(Optional.of(new Student(3L,"Meera","meera@example.com",80.0)));
  service.deleteStudent(3L);verify(repository).deleteById(3L);
 }
 @Test void deleteStudentThrowsWhenMissing(){
  when(repository.findById(99L)).thenReturn(Optional.empty());
  assertThrows(StudentNotFoundException.class,()->service.deleteStudent(99L));
  verify(repository,never()).deleteById(99L);
 }
}