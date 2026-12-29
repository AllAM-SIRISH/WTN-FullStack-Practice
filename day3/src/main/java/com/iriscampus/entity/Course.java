package com.iriscampus.entity;
import jakarta.persistence.*; import java.util.*;
@Entity public class Course {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
@Column(nullable=false,unique=true) private String title; private String courseCode;
@ManyToMany(mappedBy="courses") private Set<Student> students=new HashSet<>();
public Course(){} public Course(String title,String code){this.title=title;courseCode=code;}
public Long getId(){return id;} public String getTitle(){return title;} public void setTitle(String t){title=t;}
public String getCourseCode(){return courseCode;} public void setCourseCode(String c){courseCode=c;} public Set<Student> getStudents(){return students;}
}