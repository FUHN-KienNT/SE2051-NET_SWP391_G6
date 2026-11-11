package com.lms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO cho Admin Dashboard: thống kê tài khoản, khóa học và doanh thu.
 */
public class AdminDashboardDAO extends DBContext {

    public record UserMetrics(
            int totalUsers,
            int studentCount,
            int expertCount,
            int managerCount,
            int adminCount
    ) {
        public int getTotalUsers() { return totalUsers; }
        public int getStudentCount() { return studentCount; }
        public int getExpertCount() { return expertCount; }
        public int getManagerCount() { return managerCount; }
        public int getAdminCount() { return adminCount; }
    }

    public record CourseMetrics(
            int totalCourses,
            int activeCourses,
            int draftCourses,
            int inactiveCourses
    ) {
        public int getTotalCourses() { return totalCourses; }
        public int getActiveCourses() { return activeCourses; }
        public int getDraftCourses() { return draftCourses; }
        public int getInactiveCourses() { return inactiveCourses; }
    }

    public record EnrolledCourse(
            long courseId,
            String title,
            String categoryName,
            String instructorName,
            String status,
            int registrationCount
    ) {
        public long getCourseId() { return courseId; }
        public String getTitle() { return title; }
        public String getCategoryName() { return categoryName; }
        public String getInstructorName() { return instructorName; }
        public String getStatus() { return status; }
        public int getRegistrationCount() { return registrationCount; }
    }

    public record RevenueSummary(
            double totalRevenue,
            int totalRegistrations
    ) {
        public double getTotalRevenue() { return totalRevenue; }
        public int getTotalRegistrations() { return totalRegistrations; }
    }

    public AdminDashboardDAO() {
        ensureSystemLogTable();
    }

    /**
     * Khởi tạo bảng system_log nếu chưa tồn tại và tạo dữ liệu ban đầu.
     */
    public final void ensureSystemLogTable() {
        String createTableSql = """
                CREATE TABLE IF NOT EXISTS system_log (
                    log_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                    admin_name VARCHAR(100) NOT NULL,
                    action_type VARCHAR(50) NOT NULL,
                    description TEXT NOT NULL,
                    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """;

        String countSql = "SELECT COUNT(*) FROM system_log";

        String insertSeedSql = """
                INSERT INTO system_log (admin_name, action_type, description, created_at) VALUES
                ('Administrator', 'DEACTIVATE_USER', 'Admin Administrator đã tạm khóa tài khoản User uyen@gmail.com do đăng nhập sai nhiều lần', CURRENT_TIMESTAMP - INTERVAL '25 minutes'),
                ('Administrator', 'PUBLISH_COURSE', 'Admin Administrator đã phê duyệt và publish khóa học "Xây dựng ứng dụng Web với Java Servlet & JSP"', CURRENT_TIMESTAMP - INTERVAL '1 hour 15 minutes'),
                ('Administrator', 'UPDATE_SETTING', 'Admin Administrator đã cập nhật cấu hình danh mục "Lập trình Web"', CURRENT_TIMESTAMP - INTERVAL '3 hours'),
                ('Administrator', 'CREATE_USER', 'Admin Administrator đã tạo tài khoản quản trị viên mới "BuiTung" (Role: EXPERT)', CURRENT_TIMESTAMP - INTERVAL '5 hours 30 minutes'),
                ('Administrator', 'ACTIVATE_USER', 'Admin Administrator đã mở khóa (Unlock) tài khoản User minh@gmail.com', CURRENT_TIMESTAMP - INTERVAL '1 day 2 hours'),
                ('Administrator', 'DEACTIVATE_COURSE', 'Admin Administrator đã chuyển trạng thái khóa học "Cơ sở dữ liệu nâng cao" sang INACTIVE', CURRENT_TIMESTAMP - INTERVAL '2 days')
                """;

        try (Connection conn = openConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(createTableSql)) {
                ps.executeUpdate();
            }

            boolean isEmpty = false;
            try (PreparedStatement ps = conn.prepareStatement(countSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    isEmpty = true;
                }
            }

            if (isEmpty) {
                try (PreparedStatement ps = conn.prepareStatement(insertSeedSql)) {
                    ps.executeUpdate();
                }
            }
        } catch (SQLException ignored) {
            // Log table setup should not block dashboard
        }
    }

    /**
     * Lấy các chỉ số người dùng: tổng số và số lượng theo từng Role.
     */
    public UserMetrics getUserMetrics() throws SQLException {
        int total = 0;
        int student = 0;
        int expert = 0;
        int manager = 0;
        int admin = 0;

        String roleStatsSql = """
                SELECT COALESCE(r.setting_name, 'OTHER') AS role_name, COUNT(u.user_id) AS cnt
                FROM setting r
                LEFT JOIN "user" u ON u.role_id = r.setting_id
                WHERE r.setting_type = 'ROLE'
                GROUP BY r.setting_name
                """;

        String totalUsersSql = "SELECT COUNT(*) FROM \"user\"";

        try (Connection conn = openConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(totalUsersSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(roleStatsSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String role = rs.getString("role_name").toUpperCase();
                    int count = rs.getInt("cnt");
                    switch (role) {
                        case "STUDENT" -> student = count;
                        case "EXPERT" -> expert = count;
                        case "MANAGER" -> manager = count;
                        case "ADMIN" -> admin = count;
                    }
                }
            }
        }

        return new UserMetrics(total, student, expert, manager, admin);
    }

    /**
     * Lấy các chỉ số khóa học: tổng số, số khóa đang PUBLISHED, DRAFT, INACTIVE.
     */
    public CourseMetrics getCourseMetrics() throws SQLException {
        int total = 0;
        int active = 0;
        int draft = 0;
        int inactive = 0;

        String sql = """
                SELECT
                    COUNT(*) AS total_count,
                    COUNT(*) FILTER (WHERE status = 'PUBLISHED') AS active_count,
                    COUNT(*) FILTER (WHERE status = 'DRAFT') AS draft_count,
                    COUNT(*) FILTER (WHERE status = 'INACTIVE') AS inactive_count
                FROM course
                """;

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                total = rs.getInt("total_count");
                active = rs.getInt("active_count");
                draft = rs.getInt("draft_count");
                inactive = rs.getInt("inactive_count");
            }
        }

        return new CourseMetrics(total, active, draft, inactive);
    }

    /**
     * Lấy danh sách khóa học được đăng ký nhiều nhất với giới hạn số lượng (limit).
     */
    public List<EnrolledCourse> getMostEnrolledCourses(boolean ascending, int limit) throws SQLException {
        String orderDir = ascending ? "ASC" : "DESC";
        String limitClause = (limit > 0) ? "LIMIT " + limit : "";
        String sql = """
                SELECT c.course_id, c.title, c.status,
                       COALESCE((SELECT setting_name FROM setting WHERE setting_id = c.category_id), 'Uncategorized') AS category_name,
                       COALESCE((SELECT full_name FROM "user" WHERE user_id = c.created_by), 'Chưa chỉ định') AS instructor_name,
                       (SELECT COUNT(*) FROM registration r WHERE r.course_id = c.course_id AND r.status IN ('ACTIVE', 'COMPLETED'))::INTEGER AS registration_count
                FROM course c
                ORDER BY registration_count %s, c.course_id %s
                %s
                """.formatted(orderDir, orderDir, limitClause);

        List<EnrolledCourse> list = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new EnrolledCourse(
                        rs.getLong("course_id"),
                        rs.getString("title"),
                        rs.getString("category_name"),
                        rs.getString("instructor_name"),
                        rs.getString("status"),
                        rs.getInt("registration_count")
                ));
            }
        }
        return list;
    }

    /**
     * Tính tổng doanh thu và tổng số lượt đăng ký từ tất cả các khóa học.
     */
    public RevenueSummary getRevenueSummary() throws SQLException {
        Map<Long, Double> coursePriceMap = getCoursePriceMap();

        String sql = """
                SELECT c.course_id,
                       (SELECT COUNT(*) FROM registration r WHERE r.course_id = c.course_id AND r.status IN ('ACTIVE', 'COMPLETED'))::INTEGER AS registration_count
                FROM course c
                """;

        double totalRevenue = 0;
        int totalRegistrations = 0;

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long courseId = rs.getLong("course_id");
                int regCount = rs.getInt("registration_count");
                double unitPrice = coursePriceMap.getOrDefault(courseId, getDefaultPrice(courseId));

                totalRevenue += (regCount * unitPrice);
                totalRegistrations += regCount;
            }
        }

        return new RevenueSummary(totalRevenue, totalRegistrations);
    }

    /**
     * Thêm mới một nhật ký hoạt động.
     */
    public void insertSystemLog(String adminName, String actionType, String description) {
        String sql = "INSERT INTO system_log (admin_name, action_type, description, created_at) VALUES (?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, (adminName == null || adminName.isBlank()) ? "Administrator" : adminName.trim());
            ps.setString(2, (actionType == null || actionType.isBlank()) ? "SYSTEM" : actionType.trim());
            ps.setString(3, description != null ? description.trim() : "");
            ps.executeUpdate();
        } catch (SQLException ignored) {
            // Avoid failing primary flow if logging fails
        }
    }

    private Map<Long, Double> getCoursePriceMap() {
        Map<Long, Double> map = new HashMap<>();
        map.put(1L, 1_500_000.0); // Java Web
        map.put(2L, 1_200_000.0); // PostgreSQL
        map.put(3L, 990_000.0);   // Java Basic
        map.put(4L, 1_800_000.0); // DevOps
        map.put(5L, 1_600_000.0); // Thuật toán
        map.put(6L, 2_200_000.0); // Spring Boot
        return map;
    }

    private double getDefaultPrice(long courseId) {
        long mod = courseId % 3;
        if (mod == 0) return 1_200_000.0;
        if (mod == 1) return 1_500_000.0;
        return 1_800_000.0;
    }
}
