
package com.lms.dao;

import com.lms.model.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Queries public course data from PostgreSQL. */
public class CourseDAO extends DBContext {

    private static final String FEATURED_COURSE_QUERY = """
            SELECT c.course_id,
                   c.category_id,
                   c.title,
                   c.status,
                   c.created_by,
                   category.setting_name AS category_name,
                   creator.full_name AS instructor_name,
                   COALESCE(registration_summary.registration_count, 0)::INTEGER AS student_count,
                   COALESCE(lesson_summary.lesson_count, 0)::INTEGER AS lesson_count
            FROM course c
            JOIN setting category ON category.setting_id = c.category_id AND category.setting_type = 'CATEGORY'
            JOIN "user" creator ON creator.user_id = c.created_by
            LEFT JOIN (
                SELECT course_id, COUNT(*) AS registration_count
                FROM registration
                WHERE status IN ('ACTIVE', 'COMPLETED')
                GROUP BY course_id
            ) registration_summary ON registration_summary.course_id = c.course_id
            LEFT JOIN (
                SELECT course_id, COUNT(*) AS lesson_count
                FROM lesson
                GROUP BY course_id
            ) lesson_summary ON lesson_summary.course_id = c.course_id
            WHERE c.status = 'PUBLISHED'
            """;

    public List<Course> findTop10FeaturedCourses() throws SQLException {
        String sql = FEATURED_COURSE_QUERY + " ORDER BY student_count DESC, c.course_id DESC LIMIT 10";
        List<Course> courses = new ArrayList<>();

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                courses.add(mapCourse(resultSet));
            }
        }
        return courses;
    }

    public Optional<Course> findPublishedCourseById(long courseId) throws SQLException {
        String sql = FEATURED_COURSE_QUERY + " AND c.course_id = ?";

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapCourse(resultSet)) : Optional.empty();
            }
        }
    }

    private Course mapCourse(ResultSet resultSet) throws SQLException {
        Course course = new Course();
        course.setCourseId(resultSet.getLong("course_id"));
        course.setCategoryId(resultSet.getLong("category_id"));
        course.setTitle(resultSet.getString("title"));
        course.setStatus(resultSet.getString("status"));
        course.setCreatedBy(resultSet.getLong("created_by"));
        course.setCategoryName(resultSet.getString("category_name"));
        course.setInstructorName(resultSet.getString("instructor_name"));
        course.setStudentCount(resultSet.getInt("student_count"));
        course.setLessonCount(resultSet.getInt("lesson_count"));
        return course;
    }

}
