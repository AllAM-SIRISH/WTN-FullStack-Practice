package com.iriscampus.entity;
import jakarta.persistence.*; import java.util.*;
@Entity @Table(name="students") public class Student {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
@Column(nullable=false) private String studentName; private String rollNumber,departmentName; private double marks;
@OneToOne(cascade=CascadeType.ALL) @JoinColumn(name="address_id",unique=true) private Address address;
@ManyToOne @JoinColumn(name="department_id") private Department department;
@ManyToMany @JoinTable(name="student_courses",joinColumns=@JoinColumn(name="student_id"),inverseJoinColumns=@JoinColumn(name="course_id")) private Set<Course> courses=new HashSet<>();
public Student(){}
public Student(String n,String r,String d,double m){studentName=n;rollNumber=r;departmentName=d;marks=m;}
public Long getId(){return id;} public String getStudentName(){return studentName;} public void setStudentName(String n){studentName=n;}
public String getRollNumber(){return rollNumber;} public void setRollNumber(String r){rollNumber=r;}
public String getDepartmentName(){return departmentName;} public void setDepartmentName(String d){departmentName=d;}
public double getMarks(){return marks;} public void setMarks(double m){marks=m;}
public Address getAddress(){return address;} public void setAddress(Address a){address=a;}
public Department getDepartment(){return department;} public void setDepartment(Department d){department=d;}
public Set<Course> getCourses(){return courses;} public void setCourses(Set<Course> c){courses=c;}
}