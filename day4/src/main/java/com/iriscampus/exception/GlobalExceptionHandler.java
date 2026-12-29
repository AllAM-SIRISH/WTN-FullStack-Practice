package com.iriscampus.exception;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
 private Map<String,Object> body(HttpStatus status,String message){
  Map<String,Object> response=new LinkedHashMap<>();
  response.put("timestamp",LocalDateTime.now());response.put("status",status.value());
  response.put("error",status.getReasonPhrase());response.put("message",message);return response;
 }
 @ExceptionHandler(StudentNotFoundException.class)
 public ResponseEntity<Map<String,Object>> notFound(StudentNotFoundException ex){return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND,ex.getMessage()));}
 @ExceptionHandler(DuplicateStudentException.class)
 public ResponseEntity<Map<String,Object>> duplicate(DuplicateStudentException ex){return ResponseEntity.status(HttpStatus.CONFLICT).body(body(HttpStatus.CONFLICT,ex.getMessage()));}
 @ExceptionHandler(InvalidMarksException.class)
 public ResponseEntity<Map<String,Object>> invalidMarks(InvalidMarksException ex){return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body(HttpStatus.BAD_REQUEST,ex.getMessage()));}
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException ex){
  Map<String,Object> response=body(HttpStatus.BAD_REQUEST,"Validation failed");
  Map<String,String> errors=new LinkedHashMap<>();
  ex.getBindingResult().getFieldErrors().forEach(e->errors.put(e.getField(),e.getDefaultMessage()));
  response.put("fieldErrors",errors);return ResponseEntity.badRequest().body(response);
 }
 @ExceptionHandler(Exception.class)
 public ResponseEntity<Map<String,Object>> generic(Exception ex){return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected server error"));}
}