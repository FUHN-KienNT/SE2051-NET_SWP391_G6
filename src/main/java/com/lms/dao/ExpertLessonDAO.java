package com.lms.dao;

import com.lms.dto.ExpertLessonDTO;
import com.lms.model.Course;
import com.lms.model.CourseModule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExpertLessonDAO extends DBContext {

    private static final String LESSON_SELECT = """
            SELECT l.title, l.order_index,
                   c.title AS course_title, m.title AS module_title
            FROM lesson l
            JOIN module m ON m.module_id = l.module_id AND m.course_id = l.course_id
            JOIN course c ON c.course_id = l.course_id
            WHERE c.created_by = ?
            """;

    public static class Statistics {
        private final int totalLessons;
        private final int totalCourses;

        public Statistics(int totalLessons, int totalCourses) {
            this.totalLessons = totalLessons;
            this.totalCourses = totalCourses;
        }

        public int getTotalLessons() {
            return totalLessons;
        }

        public int getTotalCourses() {
            return totalCourses;
        }
    }

    public Statistics loadStatistics(long expertId) throws SQLException {
        String sql = """
                SELECT COUNT(DISTINCT c.course_id)::INTEGER AS total_courses,
                       COUNT(l.lesson_id)::INTEGER AS total_lessons
                FROM course c
                LEFT JOIN lesson l ON l.course_id = c.course_id
                WHERE c.created_by = ?
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, expertId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return new Statistics(resultSet.getInt("total_lessons"),
                        resultSet.getInt("total_courses"));
            }
        }
    }

    public List<Course> findCourses(long expertId) throws SQLException {
        String sql = "SELECT course_id, title FROM course WHERE created_by = ? ORDER BY title";
        List<Course> courses = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, expertId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Course course = new Course();
                    course.setCourseId(resultSet.getLong("course_id"));
                    course.setTitle(resultSet.getString("title"));
                    courses.add(course);
                }
            }
        }
        return courses;
    }

    public List<CourseModule> findModules(long expertId) throws SQLException {
        String sql = """
                SELECT m.module_id, m.course_id, m.title, m.order_index
                FROM module m
                JOIN course c ON c.course_id = m.course_id
                WHERE c.created_by = ?
                ORDER BY c.title, m.order_index, m.module_id
                """;
        List<CourseModule> modules = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, expertId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    modules.add(new CourseModule(
                            resultSet.getLong("module_id"),
                            resultSet.getLong("course_id"),
                            resultSet.getString("title"),
                            resultSet.getInt("order_index")));
                }
            }
        }
        return modules;
    }

    public int countLessons(long expertId, String keyword, Long courseId, Long moduleId)
            throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM lesson l
                JOIN module m ON m.module_id = l.module_id AND m.course_id = l.course_id
                JOIN course c ON c.course_id = l.course_id
                WHERE c.created_by = ?
                """);
        appendFilters(sql, keyword, courseId, moduleId);
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindFilters(statement, expertId, keyword, courseId, moduleId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    public List<ExpertLessonDTO> findLessons(long expertId, String keyword, Long courseId,
                                             Long moduleId, int offset, int limit)
            throws SQLException {
        StringBuilder sql = new StringBuilder(LESSON_SELECT);
        appendFilters(sql, keyword, courseId, moduleId);
        sql.append(" ORDER BY c.title, m.order_index, l.order_index, l.lesson_id LIMIT ? OFFSET ?");
        List<ExpertLessonDTO> lessons = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int parameterIndex = bindFilters(statement, expertId, keyword, courseId, moduleId);
            statement.setInt(parameterIndex++, limit);
            statement.setInt(parameterIndex, offset);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    ExpertLessonDTO lesson = new ExpertLessonDTO();
                    lesson.setTitle(resultSet.getString("title"));
                    lesson.setCourseTitle(resultSet.getString("course_title"));
                    lesson.setModuleTitle(resultSet.getString("module_title"));
                    lesson.setOrderIndex(resultSet.getInt("order_index"));
                    lessons.add(lesson);
                }
            }
        }
        return lessons;
    }

    private void appendFilters(StringBuilder sql, String keyword, Long courseId, Long moduleId) {
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND l.title ILIKE ?");
        }
        if (courseId != null) {
            sql.append(" AND c.course_id = ?");
        }
        if (moduleId != null) {
            sql.append(" AND m.module_id = ?");
        }
    }

    private int bindFilters(PreparedStatement statement, long expertId, String keyword,
                            Long courseId, Long moduleId) throws SQLException {
        int index = 1;
        statement.setLong(index++, expertId);
        if (keyword != null && !keyword.isBlank()) {
            statement.setString(index++, "%" + keyword.trim() + "%");
        }
        if (courseId != null) {
            statement.setLong(index++, courseId);
        }
        if (moduleId != null) {
            statement.setLong(index++, moduleId);
        }
        return index;
    }
}
