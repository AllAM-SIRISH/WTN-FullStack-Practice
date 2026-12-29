package com.irislearn.course.repository;

import com.irislearn.course.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByInstructorIdOrderByCreatedAtDesc(Long instructorId);
    long countByStatus(String status);

    @Query("""
        SELECT c FROM Course c
        WHERE (:includeUnpublished = true OR c.status = 'PUBLISHED')
          AND (:category IS NULL OR LOWER(c.category) = LOWER(:category))
          AND (:level IS NULL OR LOWER(c.level) = LOWER(:level))
          AND (:q IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(c.description) LIKE LOWER(CONCAT('%', :q, '%')))
    """)
    Page<Course> search(@Param("includeUnpublished") boolean includeUnpublished,
                        @Param("category") String category,
                        @Param("level") String level,
                        @Param("q") String q,
                        Pageable pageable);
}
