package com.iriscampus.exception;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestControllerAdvice public class GlobalExceptionHandler {
 @ExceptionHandler(StudentNotFoundException.class) public ResponseEntity<Map<String,String>> notFound(StudentNotFoundException ex){return ResponseEntity.status(404).body(Map.of("error",ex.getMessage()));}
 @ExceptionHandler(DuplicateStudentException.class) public ResponseEntity<Map<String,String>> duplicate(DuplicateStudentException ex){return ResponseEntity.status(409).body(Map.of("error",ex.getMessage()));}
}