package com.iriscampus.repository;
import com.iriscampus.entity.Student; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import org.springframework.data.domain.*; import java.util.*;
public interface StudentRepository extends JpaRepository<Student,Long> {
Page<Student> findByDepartmentNameIgnoreCase(String departmentName,Pageable pageable);
List<Student> findAllByOrderByStudentNameAsc(); List<Student> findAllByOrderByMarksDesc();
@Query("SELECT s FROM Student s WHERE s.marks >= :minimum ORDER BY s.marks DESC") List<Student> findStudentsWithMinimumMarks(@Param("minimum") double minimum);
@Query("SELECT s FROM Student s JOIN s.department d WHERE LOWER(d.name)=LOWER(:name)") List<Student> findByDepartmentEntityName(@Param("name") String name);
@Query("SELECT s FROM Student s JOIN s.courses c WHERE c.courseCode = :code") List<Student> findStudentsEnrolledInCourse(@Param("code") String code);
}