package com.iriscampus.model;
public class Student {
 private Long id;private String studentName,email;private Double marks;
 public Student(){} public Student(Long id,String name,String email,Double marks){this.id=id;studentName=name;this.email=email;this.marks=marks;}
 public Long getId(){return id;}public void setId(Long id){this.id=id;}
 public String getStudentName(){return studentName;}public void setStudentName(String n){studentName=n;}
 public String getEmail(){return email;}public void setEmail(String e){email=e;}
 public Double getMarks(){return marks;}public void setMarks(Double m){marks=m;}
}