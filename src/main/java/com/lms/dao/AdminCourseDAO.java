package com.lms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lms.model.Course;
import com.lms.model.Setting;

/**
 * DAO cho chức năng Course Management của System Admin. Category lấy từ bảng
 * setting (setting_type = 'CATEGORY').
 */
public class AdminCourseDAO extends DBContext {

    public AdminCourseDAO() {
        super();
        ensureSampleCourses();
    }

    private void ensureSampleCourses() {
        try (Connection conn = openConnection()) {
            // Đảm bảo các cột price, thumbnail, description, thumbnail_data, thumbnail_type tồn tại
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE course ADD COLUMN IF NOT EXISTS price NUMERIC(12, 2) NOT NULL DEFAULT 0");
                st.execute("ALTER TABLE course ADD COLUMN IF NOT EXISTS thumbnail VARCHAR(500)");
                st.execute("ALTER TABLE course ADD COLUMN IF NOT EXISTS description TEXT");
                st.execute("ALTER TABLE course ADD COLUMN IF NOT EXISTS thumbnail_data BYTEA");
                st.execute("ALTER TABLE course ADD COLUMN IF NOT EXISTS thumbnail_type VARCHAR(50)");
            } catch (SQLException ignored) {}

            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM course")) {
                if (rs.next() && rs.getInt(1) >= 8) {
                    return; // Đã đủ dữ liệu để phân trang
                }
            }

            // Lấy ID người tạo (ưu tiên user có role EXPERT, fallback 3 hoặc 1)
            long creatorId = 3;
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT user_id FROM \"user\" WHERE role_id IN (SELECT setting_id FROM setting WHERE UPPER(setting_name) = 'EXPERT' OR UPPER(setting_name) = 'ADMIN') LIMIT 1")) {
                if (rs.next()) {
                    creatorId = rs.getLong(1);
                }
            }

            // Danh sách các khóa học mẫu
            Object[][] sampleCourses = {
                {5L, "Lập trình Spring Boot & Microservices chuyên sâu", "PUBLISHED"},
                {5L, "Lập trình React.js và Redux Toolkit từ cơ bản đến nâng cao", "PUBLISHED"},
                {6L, "Tối ưu hóa truy vấn và Indexing trong PostgreSQL", "PUBLISHED"},
                {5L, "Xây dựng RESTful API chuẩn Enterprise với Jakarta EE", "DRAFT"},
                {7L, "Phát triển ứng dụng Mobile đa nền tảng với Flutter", "PUBLISHED"},
                {5L, "DevOps thực chiến: Docker, CI/CD và Kubernetes", "PUBLISHED"},
                {5L, "Nhập môn Trí tuệ nhân tạo (AI) và Machine Learning với Python", "PUBLISHED"},
                {6L, "Cấu trúc dữ liệu & Giải thuật nâng cao trong Java", "ARCHIVED"},
                {5L, "Kiến trúc hướng dịch vụ và Microservices Patterns", "PUBLISHED"},
                {6L, "Quản trị và sao lưu phục hồi cơ sở dữ liệu doanh nghiệp", "INACTIVE"}
            };

            for (Object[] sc : sampleCourses) {
                long catId = (Long) sc[0];
                String title = (String) sc[1];
                String status = (String) sc[2];

                String insertCourse = "INSERT INTO course (category_id, title, status, created_by) VALUES (?, ?, ?, ?) RETURNING course_id";
                long newCourseId;
                try (PreparedStatement ps = conn.prepareStatement(insertCourse)) {
                    ps.setLong(1, catId);
                    ps.setString(2, title);
                    ps.setString(3, status);
                    ps.setLong(4, creatorId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            newCourseId = rs.getLong(1);
                        } else {
                            continue;
                        }
                    }
                }

                // Thêm 1 module và 2 lesson mẫu cho mỗi khóa học
                String insertMod = "INSERT INTO module (course_id, title, order_index) VALUES (?, ?, 1) RETURNING module_id";
                long newModId;
                try (PreparedStatement ps = conn.prepareStatement(insertMod)) {
                    ps.setLong(1, newCourseId);
                    ps.setString(2, "Chương 1: Khởi động và thiết lập môi trường");
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            newModId = rs.getLong(1);
                        } else {
                            continue;
                        }
                    }
                }

                String insertLesson = "INSERT INTO lesson (course_id, module_id, title, order_index) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertLesson)) {
                    ps.setLong(1, newCourseId);
                    ps.setLong(2, newModId);
                    ps.setString(3, "Bài 1: Giới thiệu tổng quan");
                    ps.setInt(4, 1);
                    ps.executeUpdate();

                    ps.setLong(1, newCourseId);
                    ps.setLong(2, newModId);
                    ps.setString(3, "Bài 2: Hướng dẫn cài đặt và cấu hình dự án");
                    ps.setInt(4, 2);
                    ps.executeUpdate();
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static final String SELECT_COURSE = """
            SELECT c.course_id, c.category_id, c.title, c.status, c.created_by,
                   COALESCE(c.price, 0) AS price,
                   c.thumbnail,
                   c.description,
                   (SELECT setting_name FROM setting WHERE setting_id = c.category_id) AS category_name,
                   (SELECT full_name FROM "user" WHERE user_id = c.created_by) AS instructor_name,
                   (SELECT email FROM "user" WHERE user_id = c.created_by) AS instructor_email,
                   (SELECT COUNT(*) FROM module m WHERE m.course_id = c.course_id)::INTEGER AS module_count,
                   (SELECT COUNT(*) FROM lesson l WHERE l.course_id = c.course_id)::INTEGER AS lesson_count,
                   (SELECT COUNT(*) FROM registration r WHERE r.course_id = c.course_id
                        AND r.status IN ('ACTIVE', 'COMPLETED'))::INTEGER AS student_count,
                   0::INTEGER AS quiz_count
            FROM course c
            """;

    /**
     * Một dòng course kèm số liệu thống kê.
     */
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

    public record LessonRow(long lessonId, String title, int orderIndex, String content, String videoUrl) {

        public long getLessonId() {
            return lessonId;
        }

        public String getTitle() {
            return title;
        }

        public int getOrderIndex() {
            return orderIndex;
        }

        public String getContent() {
            return content;
        }

        public String getVideoUrl() {
            return videoUrl;
        }
    }

    /**
     * Module kèm danh sách bài học.
     */
    public record ModuleRow(long moduleId, String title, int orderIndex, List<LessonRow> lessons) {

        public long getModuleId() {
            return moduleId;
        }

        public String getTitle() {
            return title;
        }

        public int getOrderIndex() {
            return orderIndex;
        }

        public List<LessonRow> getLessons() {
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

    /**
     * Danh sách chương + bài học của khóa học (theo thứ tự).
     */
    public List<ModuleRow> findModules(long courseId) throws SQLException {
        String sql = """
                  SELECT m.module_id, m.title AS module_title, m.order_index,
                      l.lesson_id, l.title AS lesson_title, l.order_index AS lesson_order,
                      l.content AS lesson_content, l.video_url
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
                    long lessonId = rs.getLong("lesson_id");
                    if (!rs.wasNull()) {
                        current.lessons().add(new LessonRow(lessonId,
                                rs.getString("lesson_title"), rs.getInt("lesson_order"),
                                rs.getString("lesson_content"), rs.getString("video_url")));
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

    /**
     * Danh mục khóa học (setting CATEGORY đang ACTIVE).
     */
    public List<Setting> findCategories() throws SQLException {
        String sql = """
                SELECT setting_id, setting_type, setting_name, description, display_order, status
                FROM setting
                WHERE setting_type = 'CATEGORY' AND status = 'ACTIVE'
                ORDER BY display_order, setting_id
                """;
        List<Setting> list = new ArrayList<>();
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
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
        c.setPrice(rs.getDouble("price"));
        c.setThumbnail(rs.getString("thumbnail"));
        c.setDescription(rs.getString("description"));
        c.setCategoryName(rs.getString("category_name"));
        c.setInstructorName(rs.getString("instructor_name"));
        c.setLessonCount(rs.getInt("lesson_count"));
        c.setStudentCount(rs.getInt("student_count"));
        return new CourseRow(c, rs.getString("instructor_email"),
                rs.getInt("module_count"), rs.getInt("quiz_count"));
    }

    public record ExpertOption(long userId, String fullName, String email) {
        public long getUserId() { return userId; }
        public String getFullName() { return fullName; }
        public String getEmail() { return email; }
    }

    public record ThumbnailFile(byte[] data, String contentType) {
    }

    public Optional<ThumbnailFile> findThumbnail(long courseId) throws SQLException {
        String sql = "SELECT thumbnail_data, thumbnail_type FROM course WHERE course_id = ? AND thumbnail_data IS NOT NULL";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    byte[] data = rs.getBytes("thumbnail_data");
                    String type = rs.getString("thumbnail_type");
                    if (data != null && data.length > 0) {
                        return Optional.of(new ThumbnailFile(data, type));
                    }
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Danh sách giảng viên chuyên môn (Expert) để Admin chọn giao khóa học.
     */
    public List<ExpertOption> findExperts() throws SQLException {
        String sql = """
                SELECT u.user_id, u.full_name, u.email
                FROM "user" u
                WHERE u.role_id IN (SELECT setting_id FROM setting WHERE UPPER(setting_name) = 'EXPERT')
                  AND u.status = 'ACTIVE'
                ORDER BY u.full_name
                """;
        List<ExpertOption> list = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ExpertOption(rs.getLong("user_id"), rs.getString("full_name"), rs.getString("email")));
            }
        }
        return list;
    }

    /**
     * Admin tạo mới một khóa học với trạng thái mặc định DRAFT để gửi cho Expert sửa.
     * Có thể nhập hoặc không nhập module và lesson ban đầu.
     * Thumbnail được chọn tải lên từ máy dưới dạng byte[] (giống avatar).
     */
    public long createCourse(String title, long categoryId, double price, byte[] thumbnailData, String thumbnailType,
                             String description, long expertId, String moduleTitle, String lessonTitle) throws SQLException {
        boolean hasThumb = thumbnailData != null && thumbnailData.length > 0;
        String insertCourseSql = hasThumb
                ? """
                  INSERT INTO course (title, category_id, price, description, status, created_by, thumbnail_data, thumbnail_type)
                  VALUES (?, ?, ?, ?, 'DRAFT', ?, ?, ?)
                  RETURNING course_id
                  """
                : """
                  INSERT INTO course (title, category_id, price, description, status, created_by)
                  VALUES (?, ?, ?, ?, 'DRAFT', ?)
                  RETURNING course_id
                  """;

        long courseId;
        try (Connection conn = openConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(insertCourseSql)) {
                ps.setString(1, title);
                ps.setLong(2, categoryId);
                ps.setDouble(3, price);
                ps.setString(4, (description == null || description.isBlank()) ? null : description.trim());
                ps.setLong(5, expertId);
                if (hasThumb) {
                    ps.setBytes(6, thumbnailData);
                    ps.setString(7, thumbnailType);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        courseId = rs.getLong(1);
                    } else {
                        throw new SQLException("Creating course failed, no ID returned.");
                    }
                }
            }

            // Nếu có upload ảnh đại diện, lưu link relative để các trang render img src chuẩn
            if (hasThumb) {
                try (PreparedStatement psThumb = conn.prepareStatement(
                        "UPDATE course SET thumbnail = ?, url_image = ? WHERE course_id = ?")) {
                    psThumb.setString(1, "course-thumbnail?id=" + courseId);
                    psThumb.setString(2, "course-thumbnail?id=" + courseId);
                    psThumb.setLong(3, courseId);
                    psThumb.executeUpdate();
                }
            }

            // Nếu admin có nhập module (không bắt buộc)
            if (moduleTitle != null && !moduleTitle.isBlank()) {
                String insertModSql = "INSERT INTO module (course_id, title, order_index) VALUES (?, ?, 1) RETURNING module_id";
                long moduleId = -1;
                try (PreparedStatement psMod = conn.prepareStatement(insertModSql)) {
                    psMod.setLong(1, courseId);
                    psMod.setString(2, moduleTitle.trim());
                    try (ResultSet rsMod = psMod.executeQuery()) {
                        if (rsMod.next()) {
                            moduleId = rsMod.getLong(1);
                        }
                    }
                }

                // Nếu admin có nhập lesson (không bắt buộc)
                if (moduleId > 0 && lessonTitle != null && !lessonTitle.isBlank()) {
                    String insertLessonSql = "INSERT INTO lesson (course_id, module_id, title, order_index) VALUES (?, ?, ?, 1)";
                    try (PreparedStatement psLes = conn.prepareStatement(insertLessonSql)) {
                        psLes.setLong(1, courseId);
                        psLes.setLong(2, moduleId);
                        psLes.setString(3, lessonTitle.trim());
                        psLes.executeUpdate();
                    }
                }
            }
        }
        return courseId;
    }

    /**
     * Cập nhật thông tin khóa học từ màn hình Course Detail.
     * Nếu có file thumbnail mới tải lên từ máy thì cập nhật cả thumbnail_data, thumbnail_type và thumbnail.
     * Nếu không chọn file mới (thumbnailData == null) thì giữ nguyên ảnh cũ.
     */
    public boolean updateCourse(long courseId, String title, long categoryId, double price,
                                byte[] thumbnailData, String thumbnailType,
                                String description, Long expertId) throws SQLException {
        boolean hasThumb = thumbnailData != null && thumbnailData.length > 0;
        StringBuilder sql = new StringBuilder("UPDATE course SET title = ?, category_id = ?, price = ?, description = ?");
        if (hasThumb) {
            sql.append(", thumbnail_data = ?, thumbnail_type = ?, thumbnail = ?, url_image = ?");
        }
        if (expertId != null && expertId > 0) {
            sql.append(", created_by = ?");
        }
        sql.append(" WHERE course_id = ?");

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, title);
            ps.setLong(2, categoryId);
            ps.setDouble(3, price);
            ps.setString(4, (description == null || description.isBlank()) ? null : description.trim());
            int idx = 5;
            if (hasThumb) {
                ps.setBytes(idx++, thumbnailData);
                ps.setString(idx++, thumbnailType);
                ps.setString(idx++, "course-thumbnail?id=" + courseId);
                ps.setString(idx++, "course-thumbnail?id=" + courseId);
            }
            if (expertId != null && expertId > 0) {
                ps.setLong(idx++, expertId);
            }
            ps.setLong(idx, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Thêm module mới vào khóa học.
     */
    public long addModule(long courseId, String title) throws SQLException {
        String countSql = "SELECT COALESCE(MAX(order_index), 0) + 1 FROM module WHERE course_id = ?";
        int nextOrder = 1;
        try (Connection conn = openConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                ps.setLong(1, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) nextOrder = rs.getInt(1);
                }
            }
            String insertSql = "INSERT INTO module (course_id, title, order_index) VALUES (?, ?, ?) RETURNING module_id";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setLong(1, courseId);
                ps.setString(2, title.trim());
                ps.setInt(3, nextOrder);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getLong(1) : -1;
                }
            }
        }
    }

    /**
     * Thêm lesson mới vào module của khóa học.
     */
    public long addLesson(long courseId, long moduleId, String title) throws SQLException {
        String countSql = "SELECT COALESCE(MAX(order_index), 0) + 1 FROM lesson WHERE module_id = ?";
        int nextOrder = 1;
        try (Connection conn = openConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                ps.setLong(1, moduleId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) nextOrder = rs.getInt(1);
                }
            }
            String insertSql = "INSERT INTO lesson (course_id, module_id, title, order_index) VALUES (?, ?, ?, ?) RETURNING lesson_id";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setLong(1, courseId);
                ps.setLong(2, moduleId);
                ps.setString(3, title.trim());
                ps.setInt(4, nextOrder);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getLong(1) : -1;
                }
            }
        }
    }
}
