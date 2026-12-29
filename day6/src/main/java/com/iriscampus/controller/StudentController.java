package com.iriscampus.controller;
import com.iriscampus.model.Student;import com.iriscampus.service.StudentService;import com.iriscampus.exception.*;
import io.swagger.v3.oas.annotations.*;import io.swagger.v3.oas.annotations.tags.Tag;import io.swagger.v3.oas.annotations.responses.*;import io.swagger.v3.oas.annotations.media.*;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/students") @Tag(name="Students",description="Create, read, update and delete student records")
public class StudentController {
 private final StudentService service;public StudentController(StudentService s){service=s;}
 @Operation(summary="List students",description="Returns all student records currently stored in the service.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Student list returned",content=@Content(array=@ArraySchema(schema=@Schema(implementation=Student.class))))})
 @GetMapping public List<Student> all(){return service.getAll();}
 @Operation(summary="Get student by ID",description="Fetches one student by unique ID.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Student found",content=@Content(schema=@Schema(implementation=Student.class))),@ApiResponse(responseCode="404",description="Student ID does not exist")})
 @GetMapping("/{id}") public Student byId(@Parameter(description="Student ID",example="1",required=true) @PathVariable Long id){return service.getById(id);}
 @Operation(summary="Create student",description="Creates a student record. Email must be unique.")
 @ApiResponses({@ApiResponse(responseCode="201",description="Student created",content=@Content(schema=@Schema(implementation=Student.class))),@ApiResponse(responseCode="409",description="Email already registered")})
 @PostMapping public ResponseEntity<Student> create(@io.swagger.v3.oas.annotations.parameters.RequestBody(description="Student details to create",required=true,content=@Content(schema=@Schema(implementation=Student.class))) @RequestBody Student s){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(s));}
 @Operation(summary="Update student",description="Replaces the student fields for the given ID.")
 @ApiResponses({@ApiResponse(responseCode="200",description="Student updated",content=@Content(schema=@Schema(implementation=Student.class))),@ApiResponse(responseCode="404",description="Student ID does not exist"),@ApiResponse(responseCode="409",description="Email already used by another student")})
 @PutMapping("/{id}") public Student update(@Parameter(description="Student ID",example="1") @PathVariable Long id,@RequestBody Student s){return service.update(id,s);}
 @Operation(summary="Delete student",description="Deletes the student record with the given ID.")
 @ApiResponses({@ApiResponse(responseCode="204",description="Student deleted"),@ApiResponse(responseCode="404",description="Student ID does not exist")})
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@Parameter(description="Student ID",example="1") @PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}