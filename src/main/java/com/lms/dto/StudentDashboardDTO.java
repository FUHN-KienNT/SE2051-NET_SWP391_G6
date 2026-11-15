package com.lms.dto;

import com.lms.model.Course;
import java.util.List;

/** Data shown on the student's dashboard. */
public record StudentDashboardDTO(
        List<Course> learningCourses,
        List<Course> recommendedCourses,
        int completedCourseCount,
        int completedLessonCount,
        int completedLessonsThisWeek,
        int passedQuizCount) {

    public StudentDashboardDTO {
        learningCourses = List.copyOf(learningCourses);
        recommendedCourses = List.copyOf(recommendedCourses);
    }

    public static StudentDashboardDTO empty() {
        return new StudentDashboardDTO(List.of(), List.of(), 0, 0, 0, 0);
    }
}
