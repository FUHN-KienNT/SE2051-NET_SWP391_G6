package com.lms.dao;

import com.lms.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO cho Admin Dashboard: thống kê tài khoản, khóa học, doanh thu và nhật ký hoạt động.
 */
public class AdminDashboardDAO extends DBContext {

    public record UserMetrics(
            int totalUsers,
            int studentCount,
            int expertCount,
            int managerCount,
            int adminCount,
            int lockedCount,
            List<User> lockedUsers
    ) {
        public int getTotalUsers() { return totalUsers; }
        public int getStudentCount() { return studentCount; }
        public int getExpertCount() { return expertCount; }
        public int getManagerCount() { return managerCount; }
        public int getAdminCount() { return adminCount; }
        public int getLockedCount() { return lockedCount; }
        public List<User> getLockedUsers() { return lockedUsers; }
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

    public record CourseRevenue(
            long courseId,
            String title,
            String categoryName,
            double unitPrice,
            int registrationCount,
            double totalRevenue,
            double revenueSharePercent
    ) {
        public long getCourseId() { return courseId; }
        public String getTitle() { return title; }
        public String getCategoryName() { return categoryName; }
        public double getUnitPrice() { return unitPrice; }
        public int getRegistrationCount() { return registrationCount; }
        public double getTotalRevenue() { return totalRevenue; }
        public double getRevenueSharePercent() { return revenueSharePercent; }
    }

    public record ActivityLog(
            long logId,
            String adminName,
            String actionType,
            String description,
            String formattedCreatedAt
    ) {
        public long getLogId() { return logId; }
        public String getAdminName() { return adminName; }
        public String getActionType() { return actionType; }
        public String getDescription() { return description; }
        public String getFormattedCreatedAt() { return formattedCreatedAt; }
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
     * Lấy các chỉ số người dùng: tổng số, số lượng theo từng Role và tài khoản bị khóa.
     */
    public UserMetrics getUserMetrics() throws SQLException {
        int total = 0;
        int student = 0;
        int expert = 0;
        int manager = 0;
        int admin = 0;
        int locked = 0;

        String roleStatsSql = """
                SELECT COALESCE(r.setting_name, 'OTHER') AS role_name, COUNT(u.user_id) AS cnt
                FROM setting r
                LEFT JOIN "user" u ON u.role_id = r.setting_id
                WHERE r.setting_type = 'ROLE'
                GROUP BY r.setting_name
                """;

        String lockedCountSql = "SELECT COUNT(*) FROM \"user\" WHERE status = 'LOCKED'";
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

            try (PreparedStatement ps = conn.prepareStatement(lockedCountSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    locked = rs.getInt(1);
                }
            }
        }

        List<User> lockedUsers = getLockedUsers();

        return new UserMetrics(total, student, expert, manager, admin, locked, lockedUsers);
    }

    /**
     * Danh sách tài khoản đang bị khóa (LOCKED) để hỗ trợ thao tác Unlock trực tiếp.
     */
    public List<User> getLockedUsers() throws SQLException {
        String sql = """
                SELECT u.user_id, u.full_name, u.email, u.status,
                       COALESCE((SELECT setting_name FROM setting WHERE setting_id = u.role_id), 'STUDENT') AS role_name
                FROM "user" u
                WHERE u.status = 'LOCKED'
                ORDER BY u.user_id DESC
                """;
        List<User> list = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User u = new User();
                u.setUserId(rs.getLong("user_id"));
                u.setFullName(rs.getString("full_name"));
                u.setEmail(rs.getString("email"));
                u.setStatus(rs.getString("status"));
                u.setRoleName(rs.getString("role_name"));
                list.add(u);
            }
        }
        return list;
    }

    /**
     * Mở khóa tài khoản (set status = ACTIVE).
     */
    public boolean unlockUser(long userId) throws SQLException {
        String sql = "UPDATE \"user\" SET status = 'ACTIVE' WHERE user_id = ?";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            return ps.executeUpdate() > 0;
        }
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
     * Bảng danh sách những khóa học được đăng ký nhiều nhất, hỗ trợ sắp xếp Tăng/Giảm (ASC / DESC).
     * Mặc định lấy top 3 khóa học nổi bật.
     */
    public List<EnrolledCourse> getMostEnrolledCourses(boolean ascending) throws SQLException {
        return getMostEnrolledCourses(ascending, 3);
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
     * Bảng xem tổng số tiền từ việc đăng ký khóa học (Revenue breakdown per course).
     */
    public List<CourseRevenue> getCourseRevenueList() throws SQLException {
        // Map học phí chuẩn từng khóa học
        Map<Long, Double> coursePriceMap = getCoursePriceMap();

        String sql = """
                SELECT c.course_id, c.title,
                       COALESCE((SELECT setting_name FROM setting WHERE setting_id = c.category_id), 'Uncategorized') AS category_name,
                       (SELECT COUNT(*) FROM registration r WHERE r.course_id = c.course_id AND r.status IN ('ACTIVE', 'COMPLETED'))::INTEGER AS registration_count
                FROM course c
                ORDER BY registration_count DESC, c.course_id ASC
                """;

        List<CourseRevenue> rawList = new ArrayList<>();
        double totalSystemRevenue = 0;

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long courseId = rs.getLong("course_id");
                String title = rs.getString("title");
                String category = rs.getString("category_name");
                int regCount = rs.getInt("registration_count");

                double unitPrice = coursePriceMap.getOrDefault(courseId, getDefaultPrice(courseId));
                double revenue = regCount * unitPrice;
                totalSystemRevenue += revenue;

                rawList.add(new CourseRevenue(courseId, title, category, unitPrice, regCount, revenue, 0.0));
            }
        }

        // Tính % đóng góp doanh thu
        List<CourseRevenue> result = new ArrayList<>();
        for (CourseRevenue item : rawList) {
            double percent = (totalSystemRevenue > 0) ? (item.totalRevenue() * 100.0 / totalSystemRevenue) : 0.0;
            result.add(new CourseRevenue(
                    item.courseId(),
                    item.title(),
                    item.categoryName(),
                    item.unitPrice(),
                    item.registrationCount(),
                    item.totalRevenue(),
                    Math.round(percent * 10.0) / 10.0
            ));
        }

        return result;
    }

    /**
     * Lấy nhật ký hoạt động quản trị gần nhất.
     */
    public List<ActivityLog> getRecentActivityLogs(int limit) throws SQLException {
        String sql = """
                SELECT log_id, admin_name, action_type, description, created_at
                FROM system_log
                ORDER BY created_at DESC, log_id DESC
                LIMIT ?
                """;
        List<ActivityLog> logs = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("created_at");
                    String formattedDate = ts != null ? sdf.format(ts) : "";
                    logs.add(new ActivityLog(
                            rs.getLong("log_id"),
                            rs.getString("admin_name"),
                            rs.getString("action_type"),
                            rs.getString("description"),
                            formattedDate
                    ));
                }
            }
        }
        return logs;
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
