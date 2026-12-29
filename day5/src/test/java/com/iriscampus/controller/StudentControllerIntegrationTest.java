package com.iriscampus.controller;
import com.iriscampus.model.Student;import com.iriscampus.service.StudentService;import com.iriscampus.exception.GlobalExceptionHandler;import com.iriscampus.exception.StudentNotFoundException;
import org.junit.jupiter.api.Test;import org.springframework.beans.factory.annotation.Autowired;import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;import org.springframework.context.annotation.Import;import org.springframework.http.MediaType;import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.*;import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(StudentController.class) @Import(GlobalExceptionHandler.class)
class StudentControllerIntegrationTest {
 @Autowired MockMvc mockMvc;
 @MockBean StudentService service;
 @Test void getStudentReturnsJson() throws Exception {
  when(service.getStudentById(1L)).thenReturn(new Student(1L,"Ananya Rao","ananya@example.com",91.5));
  mockMvc.perform(get("/api/students/1")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
   .andExpect(jsonPath("$.studentName").value("Ananya Rao")).andExpect(jsonPath("$.marks").value(91.5));
 }
 @Test void createStudentReturns201() throws Exception {
  when(service.createStudent(any(Student.class))).thenReturn(new Student(5L,"Ravi Kumar","ravi@example.com",88.0));
  mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
   .content("{\"studentName\":\"Ravi Kumar\",\"email\":\"ravi@example.com\",\"marks\":88}"))
   .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(5)).andExpect(jsonPath("$.studentName").value("Ravi Kumar"));
 }
 @Test void missingStudentReturns404() throws Exception {
  when(service.getStudentById(404L)).thenThrow(new StudentNotFoundException(404L));
  mockMvc.perform(get("/api/students/404")).andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("Student not found with ID: 404"));
 }
 @Test void deleteReturns204() throws Exception {
  mockMvc.perform(delete("/api/students/2")).andExpect(status().isNoContent());verify(service).deleteStudent(2L);
 }
}