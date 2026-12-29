package com.iriscampus.student;
import jakarta.persistence.*;import jakarta.validation.constraints.*;
@Entity @Table(name="students") public class Student {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank private String name; @NotBlank private String department; @Email private String email;
 public Student(){} public Student(String name,String department,String email){this.name=name;this.department=department;this.email=email;}
 public Long getId(){return id;} public String getName(){return name;} public String getDepartment(){return department;} public String getEmail(){return email;}
 public void setId(Long id){this.id=id;} public void setName(String name){this.name=name;} public void setDepartment(String department){this.department=department;} public void setEmail(String email){this.email=email;}
}