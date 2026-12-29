package com.irislearn.enrollment.repository;

import com.irislearn.enrollment.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
    List<Enrollment> findByStudentIdOrderByEnrolledAtDesc(Long studentId);
    List<Enrollment> findByCourseIdOrderByEnrolledAtDesc(Long courseId);
    long countByStatus(String status);
}
