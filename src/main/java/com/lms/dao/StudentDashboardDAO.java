package com.lms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.lms.model.Course;

/**
 * Loads a student's course lists and learning statistics from PostgreSQL.
 */
public class StudentDashboardDAO extends DBContext {

    private static final String COURSE_COLUMNS = """
            c.course_id,
            c.category_id,
            c.title,
            c.status,
            c.created_by,
            c.description,
            c.thumbnail,
            COALESCE(c.duration_hours, 0)::INTEGER AS duration_hours,
            c.learning_objectives,
            c.target_audience,
            COALESCE(c.price, 0) AS price,
                   category.setting_name AS category_name,
            instructor.full_name AS instructor_name
            """;

    private static final String COURSE_JOINS = """
            JOIN setting category ON category.setting_id = c.category_id
                AND category.setting_type = 'CATEGORY'
            JOIN "user" instructor ON instructor.user_id = c.created_by
            """;

    private static final String LEARNING_COURSES_SQL = """
            SELECT %s,
                   COALESCE(course_progress.total_lessons, 0)::INTEGER AS total_lessons,
                   COALESCE(course_progress.completed_lessons, 0)::INTEGER AS completed_lessons,
                   CASE
                       WHEN COALESCE(course_progress.total_lessons, 0) = 0 THEN 0
                       ELSE FLOOR(100.0 * course_progress.completed_lessons
                                  / course_progress.total_lessons)::INTEGER
                   END AS progress
            FROM registration
            JOIN course c ON c.course_id = registration.course_id
            %s
            LEFT JOIN (
                SELECT lesson.course_id,
                       COUNT(lesson.lesson_id) AS total_lessons,
                       COUNT(lesson.lesson_id) FILTER (WHERE lesson_progress.status = 'COMPLETED')
                           AS completed_lessons
                FROM lesson
                LEFT JOIN lesson_progress
                    ON lesson_progress.lesson_id = lesson.lesson_id
                   AND lesson_progress.user_id = ?
                GROUP BY lesson.course_id
            ) course_progress ON course_progress.course_id = c.course_id
            WHERE registration.user_id = ?
              AND registration.status = 'ACTIVE'
            ORDER BY registration.enrolled_at DESC, c.course_id DESC
                        """.formatted(COURSE_COLUMNS, COURSE_JOINS);

    private static final String RECOMMENDED_COURSES_SQL = """
                        SELECT %s,
                   COALESCE(registration_summary.student_count, 0)::INTEGER AS student_count,
                   COALESCE(lesson_summary.lesson_count, 0)::INTEGER AS lesson_count
            FROM course c
                        %s
            LEFT JOIN (
                SELECT course_id, COUNT(*) AS student_count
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
              AND NOT EXISTS (
                  SELECT 1
                  FROM registration student_registration
                  WHERE student_registration.user_id = ?
                    AND student_registration.course_id = c.course_id
              )
            ORDER BY student_count DESC, c.course_id DESC
            LIMIT 3
            """.formatted(COURSE_COLUMNS, COURSE_JOINS);

    public DashboardData loadDashboard(long studentId) throws SQLException {
        try (Connection connection = openConnection()) {
            List<Course> learningCourses = loadLearningCourses(connection, studentId);
            List<Course> recommendedCourses = loadRecommendedCourses(connection, studentId);
            int completedCourseCount = countCompletedCourses(connection, studentId);
            LessonStatistics lessonStatistics = loadLessonStatistics(connection, studentId);
            int passedQuizCount = countPassedQuizzes(connection, studentId);

            return new DashboardData(learningCourses, recommendedCourses, completedCourseCount,
                    lessonStatistics.completedLessons(), lessonStatistics.completedThisWeek(),
                    passedQuizCount);
        }
    }

    private List<Course> loadLearningCourses(Connection connection, long studentId) throws SQLException {
        List<Course> courses = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(LEARNING_COURSES_SQL)) {
            statement.setLong(1, studentId);
            statement.setLong(2, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Course course = mapCourse(resultSet);
                    course.setTotalLessons(resultSet.getInt("total_lessons"));
                    course.setCompletedLessons(resultSet.getInt("completed_lessons"));
                    course.setProgress(resultSet.getInt("progress"));
                    courses.add(course);
                }
            }
        }
        return courses;
    }

    private List<Course> loadRecommendedCourses(Connection connection, long studentId) throws SQLException {
        List<Course> courses = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(RECOMMENDED_COURSES_SQL)) {
            statement.setLong(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Course course = mapCourse(resultSet);
                    course.setStudentCount(resultSet.getInt("student_count"));
                    course.setLessonCount(resultSet.getInt("lesson_count"));
                    courses.add(course);
                }
            }
        }
        return courses;
    }

    private int countCompletedCourses(Connection connection, long studentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT COUNT(*)
                FROM registration
                WHERE user_id = ? AND status = 'COMPLETED'
                """)) {
            statement.setLong(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        }
    }

    private LessonStatistics loadLessonStatistics(Connection connection, long studentId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT COUNT(*) FILTER (WHERE status = 'COMPLETED') AS completed_lessons,
                       COUNT(*) FILTER (
                           WHERE status = 'COMPLETED'
                             AND completed_at >= date_trunc('week', CURRENT_TIMESTAMP)
                       ) AS completed_this_week
                FROM lesson_progress
                WHERE user_id = ?
                """)) {
            statement.setLong(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new LessonStatistics(
                            resultSet.getInt("completed_lessons"),
                            resultSet.getInt("completed_this_week"));
                }
            }
        }
        return new LessonStatistics(0, 0);
    }

    private int countPassedQuizzes(Connection connection, long studentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT COUNT(DISTINCT quiz_attempt.quiz_id)
                FROM quiz_attempt
                JOIN quiz ON quiz.quiz_id = quiz_attempt.quiz_id
                WHERE quiz_attempt.user_id = ?
                  AND quiz_attempt.score >= quiz.pass_score
                """)) {
            statement.setLong(1, studentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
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
        course.setDescription(resultSet.getString("description"));
        course.setThumbnail(resultSet.getString("thumbnail"));
        course.setDurationHours(resultSet.getInt("duration_hours"));
        course.setLearningObjectives(parseLines(resultSet.getString("learning_objectives")));
        course.setTargetAudience(parseLines(resultSet.getString("target_audience")));
        course.setPrice(resultSet.getDouble("price"));
        return course;
    }

    private List<String> parseLines(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split("\\R"))
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();
    }

    private record LessonStatistics(int completedLessons, int completedThisWeek) {

    }

    public record DashboardData(
            List<Course> learningCourses,
            List<Course> recommendedCourses,
            int completedCourseCount,
            int completedLessonCount,
            int completedLessonsThisWeek,
            int passedQuizCount) {

        public DashboardData {
            learningCourses = List.copyOf(learningCourses);
            recommendedCourses = List.copyOf(recommendedCourses);
        }

        public static DashboardData empty() {
            return new DashboardData(List.of(), List.of(), 0, 0, 0, 0);
        }
    }
}
