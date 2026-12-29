package com.irislearn.assessment.repository;

import com.irislearn.assessment.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByQuizIdAndStudentIdOrderByStartedAtDesc(Long quizId, Long studentId);
    List<QuizAttempt> findByCourseIdAndStudentId(Long courseId, Long studentId);
}
