package com.lms.dao;

import com.lms.dto.ExpertLessonDTO;
import com.lms.model.Course;
import com.lms.model.CourseModule;
import com.lms.model.Lesson;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExpertLessonDAO extends DBContext {

    private static final String LESSON_SELECT = """
            SELECT l.lesson_id, l.title, l.order_index,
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
                SELECT m.module_id, m.course_id, m.title, m.order_index,
                       COALESCE(MAX(l.order_index), 0) + 1 AS next_lesson_order
                FROM module m
                JOIN course c ON c.course_id = m.course_id
                LEFT JOIN lesson l ON l.module_id = m.module_id AND l.course_id = m.course_id
                WHERE c.created_by = ?
                GROUP BY c.title, m.module_id, m.course_id, m.title, m.order_index
                ORDER BY c.title, m.order_index, m.module_id
                """;
        List<CourseModule> modules = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, expertId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    CourseModule module = new CourseModule(
                            resultSet.getLong("module_id"),
                            resultSet.getLong("course_id"),
                            resultSet.getString("title"),
                            resultSet.getInt("order_index"));
                    module.setNextLessonOrder(resultSet.getInt("next_lesson_order"));
                    modules.add(module);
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
                    lesson.setLessonId(resultSet.getLong("lesson_id"));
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

    /**
     * Load full lesson detail for the Expert Lesson Detail screen.
     * Returns empty if the lesson does not exist or does not belong to the expert.
     */
    public Optional<Lesson> findLessonDetail(long lessonId, long expertId) throws SQLException {
        String sql = """
                SELECT l.lesson_id, l.module_id, l.course_id, l.title,
                       l.order_index, l.content, l.video_url
                FROM lesson l
                JOIN course c ON c.course_id = l.course_id
                WHERE l.lesson_id = ?
                  AND c.created_by = ?
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, lessonId);
            statement.setLong(2, expertId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Lesson lesson = new Lesson();
                    lesson.setLessonId(resultSet.getLong("lesson_id"));
                    lesson.setModuleId(resultSet.getLong("module_id"));
                    lesson.setCourseId(resultSet.getLong("course_id"));
                    lesson.setTitle(resultSet.getString("title"));
                    lesson.setOrderIndex(resultSet.getInt("order_index"));
                    lesson.setContent(resultSet.getString("content"));
                    lesson.setVideoUrl(resultSet.getString("video_url"));
                    return Optional.of(lesson);
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Update an existing lesson's editable fields (title, module, order, content, video URL).
     * Only updates if the lesson belongs to a course created by the expert.
     * @return true if exactly one row was updated
     */
    public boolean updateLesson(long lessonId, long expertId, String title, long moduleId,
                                int orderIndex, String content, String videoUrl)
            throws SQLException {
        String sql = """
                UPDATE lesson
                SET title       = ?,
                    module_id   = ?,
                    order_index = ?,
                    content     = ?,
                    video_url   = ?
                WHERE lesson_id = ?
                  AND course_id IN (SELECT course_id FROM course WHERE created_by = ?)
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);
            statement.setLong(2, moduleId);
            statement.setInt(3, orderIndex);
            statement.setString(4, content);
            statement.setString(5, videoUrl);
            statement.setLong(6, lessonId);
            statement.setLong(7, expertId);
            return statement.executeUpdate() == 1;
        }
    }

    public Optional<Long> createLesson(long expertId, long courseId, long moduleId,
                                       String title, int orderIndex, String content, String videoUrl)
            throws SQLException {
        String sql = """
                INSERT INTO lesson (course_id, module_id, title, order_index, content, video_url)
                SELECT m.course_id, m.module_id, ?, ?, ?, ?
                FROM module m
                JOIN course c ON c.course_id = m.course_id
                WHERE c.course_id = ?
                  AND m.module_id = ?
                  AND c.created_by = ?
                RETURNING lesson_id
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);
            statement.setInt(2, orderIndex);
            statement.setString(3, content);
            statement.setString(4, videoUrl);
            statement.setLong(5, courseId);
            statement.setLong(6, moduleId);
            statement.setLong(7, expertId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? Optional.of(resultSet.getLong("lesson_id"))
                        : Optional.empty();
            }
        }
    }

    public Optional<Long> createLessonInNewModule(long expertId, long courseId,
                                                  String moduleTitle, String lessonTitle,
                                                  int lessonOrder, String content, String videoUrl)
            throws SQLException {
        String lockCourseSql = """
                SELECT course_id
                FROM course
                WHERE course_id = ? AND created_by = ?
                FOR UPDATE
                """;
        String nextModuleOrderSql =
                "SELECT COALESCE(MAX(order_index), 0) + 1 FROM module WHERE course_id = ?";
        String insertModuleSql = """
                INSERT INTO module (course_id, title, order_index)
                VALUES (?, ?, ?)
                RETURNING module_id
                """;
        String insertLessonSql = """
                INSERT INTO lesson (course_id, module_id, title, order_index, content, video_url)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING lesson_id
                """;

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(lockCourseSql)) {
                    statement.setLong(1, courseId);
                    statement.setLong(2, expertId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            connection.rollback();
                            return Optional.empty();
                        }
                    }
                }

                int moduleOrder;
                try (PreparedStatement statement = connection.prepareStatement(nextModuleOrderSql)) {
                    statement.setLong(1, courseId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        resultSet.next();
                        moduleOrder = resultSet.getInt(1);
                    }
                }

                long moduleId;
                try (PreparedStatement statement = connection.prepareStatement(insertModuleSql)) {
                    statement.setLong(1, courseId);
                    statement.setString(2, moduleTitle);
                    statement.setInt(3, moduleOrder);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            connection.rollback();
                            return Optional.empty();
                        }
                        moduleId = resultSet.getLong("module_id");
                    }
                }

                Optional<Long> lessonId;
                try (PreparedStatement statement = connection.prepareStatement(insertLessonSql)) {
                    statement.setLong(1, courseId);
                    statement.setLong(2, moduleId);
                    statement.setString(3, lessonTitle);
                    statement.setInt(4, lessonOrder);
                    statement.setString(5, content);
                    statement.setString(6, videoUrl);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        lessonId = resultSet.next()
                                ? Optional.of(resultSet.getLong("lesson_id"))
                                : Optional.empty();
                    }
                }
                if (lessonId.isEmpty()) {
                    connection.rollback();
                    return Optional.empty();
                }

                connection.commit();
                return lessonId;
            } catch (SQLException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        }
    }

    public boolean deleteLesson(long lessonId, long expertId) throws SQLException {
        String sql = """
                DELETE FROM lesson l
                USING course c
                WHERE l.course_id = c.course_id
                  AND l.lesson_id = ?
                  AND c.created_by = ?
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, lessonId);
            statement.setLong(2, expertId);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Find modules belonging to a specific course owned by the expert.
     */
    public List<CourseModule> findModulesByCourse(long courseId, long expertId) throws SQLException {
        String sql = """
                SELECT m.module_id, m.course_id, m.title, m.order_index
                FROM module m
                JOIN course c ON c.course_id = m.course_id
                WHERE m.course_id = ? AND c.created_by = ?
                ORDER BY m.order_index, m.module_id
                """;
        List<CourseModule> modules = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, courseId);
            statement.setLong(2, expertId);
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
}
