package com.lms.dao;

import com.lms.model.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Queries public course data from PostgreSQL. */
public class CourseDAO extends DBContext {

    private static final String BASE_SELECT = """
            SELECT c.course_id,
                   c.category_id,
                   c.title,
                   c.status,
                   c.created_by,
                   c.description,
                   c.thumbnail,
                   c.duration_hours,
                   c.learning_objectives,
                   c.target_audience,
                   c.price,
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
    //Performan
    public List<Course> findTop10FeaturedCourses() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY student_count DESC, c.course_id DESC LIMIT 10";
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
        String sql = BASE_SELECT + " AND c.course_id = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapCourse(resultSet)) : Optional.empty();
            }
        }
    }

    public List<Course> findPublishedCourses(String keyword, String category, String instructor,
                                             int page, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, keyword, category, instructor);
        sql.append(" ORDER BY c.course_id DESC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(Math.max(0, (page - 1) * pageSize));

        List<Course> courses = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindParams(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    courses.add(mapCourse(rs));
                }
            }
        }
        return courses;
    }

    public int countPublishedCourses(String keyword, String category, String instructor) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM course c
                JOIN setting category ON category.setting_id = c.category_id AND category.setting_type = 'CATEGORY'
                JOIN "user" creator ON creator.user_id = c.created_by
                WHERE c.status = 'PUBLISHED'
                """);
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, keyword, category, instructor);

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindParams(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<String> findPublishedCategories() throws SQLException {
        String sql = """
                SELECT DISTINCT category.setting_name
                FROM course c
                JOIN setting category ON category.setting_id = c.category_id AND category.setting_type = 'CATEGORY'
                WHERE c.status = 'PUBLISHED'
                ORDER BY category.setting_name
                """;
        List<String> list = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        }
        return list;
    }

    public List<String> findPublishedInstructors() throws SQLException {
        String sql = """
                SELECT DISTINCT creator.full_name
                FROM course c
                JOIN "user" creator ON creator.user_id = c.created_by
                WHERE c.status = 'PUBLISHED'
                  AND creator.full_name IS NOT NULL
                  AND TRIM(creator.full_name) <> ''
                ORDER BY creator.full_name
                """;
        List<String> list = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        }
        return list;
    }

    private void appendFilters(StringBuilder sql, List<Object> params,
                               String keyword, String category, String instructor) {
        if (keyword != null && !keyword.isBlank()) {
            sql.append("""
                     AND (
                        c.title ILIKE ?
                        OR COALESCE(c.description, '') ILIKE ?
                        OR category.setting_name ILIKE ?
                     )
                    """);
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (category != null && !category.isBlank() && !"all".equalsIgnoreCase(category.trim())) {
            sql.append(" AND LOWER(category.setting_name) = LOWER(?) ");
            params.add(category.trim());
        }
        if (instructor != null && !instructor.isBlank() && !"all".equalsIgnoreCase(instructor.trim())) {
            sql.append(" AND LOWER(creator.full_name) = LOWER(?) ");
            params.add(instructor.trim());
        }
    }

    private void bindParams(PreparedStatement statement, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object value = params.get(i);
            if (value instanceof Integer) {
                statement.setInt(i + 1, (Integer) value);
            } else if (value instanceof Long) {
                statement.setLong(i + 1, (Long) value);
            } else {
                statement.setString(i + 1, value == null ? null : value.toString());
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

        try {
            course.setDescription(resultSet.getString("description"));
        } catch (SQLException ignored) {
        }
        try {
            course.setThumbnail(resultSet.getString("thumbnail"));
        } catch (SQLException ignored) {
        }
        try {
            course.setDurationHours(resultSet.getInt("duration_hours"));
        } catch (SQLException ignored) {
        }
        try {
            course.setLearningObjectives(parseMultiline(resultSet.getString("learning_objectives")));
        } catch (SQLException ignored) {
        }
        try {
            course.setTargetAudience(parseMultiline(resultSet.getString("target_audience")));
        } catch (SQLException ignored) {
        }
        try {
            course.setPrice(resultSet.getDouble("price"));
        } catch (SQLException ignored) {
            course.setPrice(0);
        }

        return course;
    }

    /** Tách text nhiều dòng (hoặc JSON array đơn giản) thành List. */
    private List<String> parseMultiline(String raw) {
        if (raw == null || raw.isBlank()) {
            return new ArrayList<>();
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            String inner = trimmed.substring(1, trimmed.length() - 1).trim();
            if (inner.isEmpty()) {
                return new ArrayList<>();
            }
            return Arrays.stream(inner.split(","))
                    .map(s -> s.trim().replaceAll("^\"|\"$", ""))
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }
        return Arrays.stream(trimmed.split("\\R"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}