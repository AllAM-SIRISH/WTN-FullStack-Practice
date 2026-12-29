package com.irislearn.enrollment;

import com.irislearn.enrollment.entity.Enrollment;
import com.irislearn.enrollment.service.EnrollmentService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentProgressTest {

    @Test
    void calculatesProgressAndEligibilityCorrectly() {
        EnrollmentService svc = new EnrollmentService(null, null, null, null, null, null,
                "http://localhost:8083", "http://localhost:8086", "http://localhost:8087", "iris.enrollment.events");
        Enrollment e = new Enrollment();
        e.setTotalLessons(10);
        e.setCompletedLessonsCount(10);
        e.setTotalAssignments(1);
        e.setAssignmentsCompleted(1);
        e.setTotalQuizzes(1);
        e.setQuizzesPassed(0);

        svc.recalculate(e);
        assertEquals(new BigDecimal("100.00"), e.getLessonProgressPct());
        assertEquals(new BigDecimal("75.00"), e.getOverallProgressPct());
        assertFalse(e.isCompletionEligible());

        e.setQuizzesPassed(1);
        svc.recalculate(e);
        assertEquals(new BigDecimal("100.00"), e.getOverallProgressPct());
        assertTrue(e.isCompletionEligible());
    }
}
