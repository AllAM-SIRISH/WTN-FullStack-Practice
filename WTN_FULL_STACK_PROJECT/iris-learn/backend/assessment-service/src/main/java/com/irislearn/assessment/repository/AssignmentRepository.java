package com.irislearn.assessment.repository;

import com.irislearn.assessment.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByCourseIdOrderByCreatedAtAsc(Long courseId);
    long countByCourseIdAndRequiredTrue(Long courseId);
}
