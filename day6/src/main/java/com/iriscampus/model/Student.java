package com.iriscampus.model;
import io.swagger.v3.oas.annotations.media.Schema;
@Schema(description="Student details managed by Iris Campus")
public class Student {
 @Schema(description="Unique student ID",example="1",accessMode=Schema.AccessMode.READ_ONLY) private Long id;
 @Schema(description="Student's full name",example="Ananya Rao",requiredMode=Schema.RequiredMode.REQUIRED) private String studentName;
 @Schema(description="Student email address",example="ananya@example.com",requiredMode=Schema.RequiredMode.REQUIRED) private String email;
 @Schema(description="Marks from 0 to 100",example="91.5",minimum="0",maximum="100",requiredMode=Schema.RequiredMode.REQUIRED) private Double marks;
 public Student(){} public Student(Long id,String name,String email,Double marks){this.id=id;studentName=name;this.email=email;this.marks=marks;}
 public Long getId(){return id;}public void setId(Long id){this.id=id;}
 public String getStudentName(){return studentName;}public void setStudentName(String n){studentName=n;}
 public String getEmail(){return email;}public void setEmail(String e){email=e;}
 public Double getMarks(){return marks;}public void setMarks(Double m){marks=m;}
}