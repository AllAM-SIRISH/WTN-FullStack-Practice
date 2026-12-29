package com.irislearn.content.repository;

import com.irislearn.content.entity.CourseContent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContentRepository extends JpaRepository<CourseContent, Long> {
    List<CourseContent> findByCourseIdOrderByOrderIndexAsc(Long courseId);
}
