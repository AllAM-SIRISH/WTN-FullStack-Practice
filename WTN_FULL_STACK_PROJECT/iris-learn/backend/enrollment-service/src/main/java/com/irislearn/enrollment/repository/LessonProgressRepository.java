package com.irislearn.enrollment.repository;

import com.irislearn.enrollment.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    boolean existsByStudentIdAndCourseIdAndLessonId(Long studentId, Long courseId, Long lessonId);
    List<LessonProgress> findByStudentIdAndCourseId(Long studentId, Long courseId);
    long countByStudentIdAndCourseId(Long studentId, Long courseId);
    void deleteByStudentIdAndCourseId(Long studentId, Long courseId);
}
