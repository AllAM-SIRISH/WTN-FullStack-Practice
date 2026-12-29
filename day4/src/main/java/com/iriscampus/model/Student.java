package com.iriscampus.model;
import jakarta.validation.constraints.*;
public class Student {
 private Long id;
 @NotBlank(message="Student name is required")
 @Size(min=2,max=60,message="Student name must be between 2 and 60 characters")
 private String studentName;
 @NotBlank(message="Email is required")
 @Email(message="Please provide a valid email address")
 private String email;
 @NotNull(message="Marks are required")
 @DecimalMin(value="0.0",message="Marks cannot be less than 0")
 @DecimalMax(value="100.0",message="Marks cannot exceed 100")
 private Double marks;
 public Student(){}
 public Student(Long id,String studentName,String email,Double marks){this.id=id;this.studentName=studentName;this.email=email;this.marks=marks;}
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getStudentName(){return studentName;} public void setStudentName(String n){studentName=n;}
 public String getEmail(){return email;} public void setEmail(String e){email=e;}
 public Double getMarks(){return marks;} public void setMarks(Double m){marks=m;}
}