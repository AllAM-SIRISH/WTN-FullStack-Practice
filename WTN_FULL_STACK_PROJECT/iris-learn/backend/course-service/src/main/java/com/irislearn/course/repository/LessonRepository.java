package com.irislearn.course.repository;

import com.irislearn.course.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByCourseIdOrderByOrderIndexAsc(Long courseId);
    long countByCourseIdAndMandatoryTrue(Long courseId);
    long countByCourseId(Long courseId);
}
