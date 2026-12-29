package com.irislearn.assessment.repository;

import com.irislearn.assessment.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByCourseIdOrderByIdAsc(Long courseId);
    long countByCourseIdAndRequiredTrue(Long courseId);
}
