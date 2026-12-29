package com.iriscampus.entity;
import jakarta.persistence.*; import java.util.*;
@Entity public class Department {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
@Column(nullable=false,unique=true) private String name;
@OneToMany(mappedBy="department") private List<Student> students=new ArrayList<>();
public Department(){} public Department(String name){this.name=name;}
public Long getId(){return id;} public String getName(){return name;} public void setName(String n){name=n;} public List<Student> getStudents(){return students;}
}