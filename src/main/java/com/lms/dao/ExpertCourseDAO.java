package com.lms.dao;

import com.lms.model.Category;
import com.lms.model.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Queries courses and dashboard statistics owned by an expert. */
public class ExpertCourseDAO extends DBContext {

    public record DashboardStats(int totalCourses, int totalLessons, int totalStudents) {}

    private static final String COURSE_SELECT = """
            SELECT c.course_id,
                   c.category_id,
                   c.title,
                   c.status,
                   c.thumbnail,
                   category.setting_name AS category_name,
                   creator.full_name AS instructor_name,
                   COALESCE(lesson_summary.lesson_count, 0)::INTEGER AS lesson_count,
                   COALESCE(registration_summary.student_count, 0)::INTEGER AS student_count
            FROM course c
            JOIN setting category
              ON category.setting_id = c.category_id
             AND category.setting_type = 'CATEGORY'
            JOIN "user" creator ON creator.user_id = c.created_by
            LEFT JOIN (
                SELECT course_id, COUNT(*) AS lesson_count
                FROM lesson
                GROUP BY course_id
            ) lesson_summary ON lesson_summary.course_id = c.course_id
            LEFT JOIN (
                SELECT course_id, COUNT(*) AS student_count
                FROM registration
                WHERE status IN ('ACTIVE', 'COMPLETED')
                GROUP BY course_id
            ) registration_summary ON registration_summary.course_id = c.course_id
            WHERE c.created_by = ?
            """;

    public List<Course> findCourses(long expertId, String keyword, Long categoryId,
                                    int offset, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(COURSE_SELECT);
        List<Object> parameters = new ArrayList<>();
        parameters.add(expertId);
        appendFilters(sql, parameters, keyword, categoryId);
        sql.append(" ORDER BY c.course_id DESC LIMIT ? OFFSET ?");
        parameters.add(limit);
        parameters.add(offset);

        List<Course> courses = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindParameters(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    courses.add(mapCourse(resultSet));
                }
            }
        }
        return courses;
    }

    public int countCourses(long expertId, String keyword, Long categoryId) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM course c
                JOIN setting category
                  ON category.setting_id = c.category_id
                 AND category.setting_type = 'CATEGORY'
                WHERE c.created_by = ?
                """);
        List<Object> parameters = new ArrayList<>();
        parameters.add(expertId);
        appendFilters(sql, parameters, keyword, categoryId);

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindParameters(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        }
    }

    public List<Category> findCategories(long expertId) throws SQLException {
        String sql = """
                SELECT DISTINCT category.setting_id, category.setting_name
                FROM course c
                JOIN setting category
                  ON category.setting_id = c.category_id
                 AND category.setting_type = 'CATEGORY'
                WHERE c.created_by = ?
                ORDER BY category.setting_name
                """;
        List<Category> categories = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, expertId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    categories.add(new Category(
                            resultSet.getLong("setting_id"),
                            resultSet.getString("setting_name")));
                }
            }
        }
        return categories;
    }

    public DashboardStats loadStats(long expertId) throws SQLException {
        String sql = """
                SELECT COUNT(*)::INTEGER AS total_courses,
                       COALESCE(SUM((
                           SELECT COUNT(*)
                           FROM lesson l
                           WHERE l.course_id = c.course_id
                       )), 0)::INTEGER AS total_lessons,
                       COALESCE(SUM((
                           SELECT COUNT(*)
                           FROM registration r
                           WHERE r.course_id = c.course_id
                             AND r.status IN ('ACTIVE', 'COMPLETED')
                       )), 0)::INTEGER AS total_students
                FROM course c
                WHERE c.created_by = ?
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, expertId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new DashboardStats(
                            resultSet.getInt("total_courses"),
                            resultSet.getInt("total_lessons"),
                            resultSet.getInt("total_students"));
                }
            }
        }
        return new DashboardStats(0, 0, 0);
    }

    private void appendFilters(StringBuilder sql, List<Object> parameters,
                               String keyword, Long categoryId) {
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (c.title ILIKE ? OR category.setting_name ILIKE ?) ");
            String pattern = "%" + keyword.trim() + "%";
            parameters.add(pattern);
            parameters.add(pattern);
        }
        if (categoryId != null) {
            sql.append(" AND c.category_id = ? ");
            parameters.add(categoryId);
        }
    }

    private void bindParameters(PreparedStatement statement, List<Object> parameters)
            throws SQLException {
        for (int i = 0; i < parameters.size(); i++) {
            Object value = parameters.get(i);
            if (value instanceof Long longValue) {
                statement.setLong(i + 1, longValue);
            } else if (value instanceof Integer intValue) {
                statement.setInt(i + 1, intValue);
            } else {
                statement.setString(i + 1, value.toString());
            }
        }
    }

    private Course mapCourse(ResultSet resultSet) throws SQLException {
        Course course = new Course();
        course.setCourseId(resultSet.getLong("course_id"));
        course.setCategoryId(resultSet.getLong("category_id"));
        course.setTitle(resultSet.getString("title"));
        course.setStatus(resultSet.getString("status"));
        course.setThumbnail(resultSet.getString("thumbnail"));
        course.setCategoryName(resultSet.getString("category_name"));
        course.setInstructorName(resultSet.getString("instructor_name"));
        course.setLessonCount(resultSet.getInt("lesson_count"));
        course.setStudentCount(resultSet.getInt("student_count"));
        return course;
    }

}
