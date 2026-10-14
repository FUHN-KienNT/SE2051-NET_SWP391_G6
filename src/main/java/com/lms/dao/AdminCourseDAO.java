package com.lms.dao;

import com.lms.model.Course;
import com.lms.model.Setting;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO cho chức năng Course Management của System Admin.
 * Category lấy từ bảng setting (setting_type = 'CATEGORY').
 */
public class AdminCourseDAO extends DBContext {

    private static final String SELECT_COURSE = """
            SELECT c.course_id, c.category_id, c.title, c.status, c.created_by,
                   cat.setting_name AS category_name,
                   creator.full_name AS instructor_name,
                   creator.email AS instructor_email,
                   (SELECT COUNT(*) FROM module m WHERE m.course_id = c.course_id)::INTEGER AS module_count,
                   (SELECT COUNT(*) FROM lesson l WHERE l.course_id = c.course_id)::INTEGER AS lesson_count,
                   (SELECT COUNT(*) FROM registration r WHERE r.course_id = c.course_id
                        AND r.status IN ('ACTIVE', 'COMPLETED'))::INTEGER AS student_count,
                   (SELECT COUNT(*) FROM quiz q WHERE q.course_id = c.course_id)::INTEGER AS quiz_count
            FROM course c
            LEFT JOIN setting cat ON cat.setting_id = c.category_id AND cat.setting_type = 'CATEGORY'
            LEFT JOIN "user" creator ON creator.user_id = c.created_by
            """;

    /** Một dòng course kèm số liệu thống kê. */
    public record CourseRow(Course course, String instructorEmail, int moduleCount, int quizCount) {
        public Course getCourse() {
            return course;
        }

        public String getInstructorEmail() {
            return instructorEmail;
        }

        public int getModuleCount() {
            return moduleCount;
        }

        public int getQuizCount() {
            return quizCount;
        }
    }

    /** Module kèm danh sách tên bài học. */
    public record ModuleRow(long moduleId, String title, int orderIndex, List<String> lessons) {
        public long getModuleId() {
            return moduleId;
        }

        public String getTitle() {
            return title;
        }

        public int getOrderIndex() {
            return orderIndex;
        }

        public List<String> getLessons() {
            return lessons;
        }
    }

    public List<CourseRow> search(String keyword, Long categoryId, String status, int offset, int limit)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_COURSE).append(" WHERE 1=1");
        List<Object> params = buildFilter(sql, keyword, categoryId, status);
        sql.append(" ORDER BY c.course_id DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<CourseRow> rows = new ArrayList<>();
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapRow(rs));
                }
            }
        }
        return rows;
    }

    public int count(String keyword, Long categoryId, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM course c WHERE 1=1");
        List<Object> params = buildFilter(sql, keyword, categoryId, status);

        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Optional<CourseRow> findById(long courseId) throws SQLException {
        String sql = SELECT_COURSE + " WHERE c.course_id = ?";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    /** Danh sách chương + bài học của khóa học (theo thứ tự). */
    public List<ModuleRow> findModules(long courseId) throws SQLException {
        String sql = """
                SELECT m.module_id, m.title AS module_title, m.order_index,
                       l.title AS lesson_title
                FROM module m
                LEFT JOIN lesson l ON l.module_id = m.module_id
                WHERE m.course_id = ?
                ORDER BY m.order_index, m.module_id, l.order_index, l.lesson_id
                """;
        List<ModuleRow> modules = new ArrayList<>();
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                ModuleRow current = null;
                while (rs.next()) {
                    long moduleId = rs.getLong("module_id");
                    if (current == null || current.moduleId() != moduleId) {
                        current = new ModuleRow(moduleId, rs.getString("module_title"),
                                rs.getInt("order_index"), new ArrayList<>());
                        modules.add(current);
                    }
                    String lesson = rs.getString("lesson_title");
                    if (lesson != null) {
                        current.lessons().add(lesson);
                    }
                }
            }
        }
        return modules;
    }

    public boolean updateStatus(long courseId, String status) throws SQLException {
        String sql = "UPDATE course SET status = ? WHERE course_id = ?";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, courseId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Danh mục khóa học (setting CATEGORY đang ACTIVE). */
    public List<Setting> findCategories() throws SQLException {
        String sql = """
                SELECT setting_id, setting_type, setting_name, description, display_order, status
                FROM setting
                WHERE setting_type = 'CATEGORY' AND status = 'ACTIVE'
                ORDER BY display_order, setting_id
                """;
        List<Setting> list = new ArrayList<>();
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Setting s = new Setting();
                s.setSettingId(rs.getLong("setting_id"));
                s.setSettingType(rs.getString("setting_type"));
                s.setSettingName(rs.getString("setting_name"));
                s.setDescription(rs.getString("description"));
                s.setDisplayOrder(rs.getInt("display_order"));
                s.setStatus(rs.getString("status"));
                list.add(s);
            }
        }
        return list;
    }

    // =========================
    // HELPERS
    // =========================
    private List<Object> buildFilter(StringBuilder sql, String keyword, Long categoryId, String status) {
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND LOWER(c.title) LIKE LOWER(?)");
            params.add("%" + keyword.trim() + "%");
        }
        if (categoryId != null) {
            sql.append(" AND c.category_id = ?");
            params.add(categoryId);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND c.status = ?");
            params.add(status);
        }
        return params;
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private CourseRow mapRow(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setCourseId(rs.getLong("course_id"));
        c.setCategoryId(rs.getLong("category_id"));
        c.setTitle(rs.getString("title"));
        c.setStatus(rs.getString("status"));
        c.setCreatedBy(rs.getLong("created_by"));
        c.setCategoryName(rs.getString("category_name"));
        c.setInstructorName(rs.getString("instructor_name"));
        c.setLessonCount(rs.getInt("lesson_count"));
        c.setStudentCount(rs.getInt("student_count"));
        return new CourseRow(c, rs.getString("instructor_email"),
                rs.getInt("module_count"), rs.getInt("quiz_count"));
    }
}
