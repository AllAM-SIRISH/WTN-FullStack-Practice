package com.irislearn.course.repository;

import com.irislearn.course.entity.CourseFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CourseFeedbackRepository extends JpaRepository<CourseFeedback, Long> {
    List<CourseFeedback> findByCourseIdAndHiddenFalseOrderByCreatedAtDesc(Long courseId);
    List<CourseFeedback> findByCourseIdOrderByCreatedAtDesc(Long courseId);
    Optional<CourseFeedback> findByCourseIdAndStudentId(Long courseId, Long studentId);
}
