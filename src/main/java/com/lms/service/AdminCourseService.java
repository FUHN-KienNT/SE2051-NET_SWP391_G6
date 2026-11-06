package com.lms.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.lms.dao.AdminCourseDAO;
import com.lms.dao.LessonDAO;
import com.lms.model.Setting;

/**
 * Nghiệp vụ Course Management cho System Admin. Luồng: JSP ->
 * AdminCourseServlet (controller) -> AdminCourseService -> AdminCourseDAO.
 */
public class AdminCourseService {

    public static final int PAGE_SIZE = 10;
    public static final String STATUS_PUBLISHED = "PUBLISHED";
    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_ARCHIVED = "ARCHIVED";
    public static final Set<String> VALID_STATUSES = Set.of("DRAFT", "PUBLISHED", "ARCHIVED", "INACTIVE");

    private final AdminCourseDAO courseDAO;
    private final LessonDAO lessonDAO;

    public AdminCourseService() {
        this(new AdminCourseDAO(), new LessonDAO());
    }

    public AdminCourseService(AdminCourseDAO courseDAO) {
        this(courseDAO, new LessonDAO());
    }

    public AdminCourseService(AdminCourseDAO courseDAO, LessonDAO lessonDAO) {
        this.courseDAO = courseDAO;
        this.lessonDAO = lessonDAO;
    }

    /**
     * Kết quả phân trang.
     */
    public record CoursePage(List<AdminCourseDAO.CourseRow> courses, int currentPage,
            int totalPages, int totalCourses) {

        public List<AdminCourseDAO.CourseRow> getCourses() {
            return courses;
        }

        public int getCurrentPage() {
            return currentPage;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public int getTotalCourses() {
            return totalCourses;
        }
    }

    /**
     * Dữ liệu trang chi tiết.
     */
    public record CourseDetail(AdminCourseDAO.CourseRow course, List<AdminCourseDAO.ModuleRow> modules) {

        public AdminCourseDAO.CourseRow getCourse() {
            return course;
        }

        public List<AdminCourseDAO.ModuleRow> getModules() {
            return modules;
        }
    }

    /**
     * Kết quả cập nhật trạng thái khóa học.
     */
    public record StatusUpdateResult(String message, String courseTitle, String newStatus) {

        public String getMessage() {
            return message;
        }

        public String getCourseTitle() {
            return courseTitle;
        }

        public String getNewStatus() {
            return newStatus;
        }
    }

    // =========================
    // QUERY
    // =========================
    public List<Setting> getCategories() {
        try {
            return courseDAO.findCategories();
        } catch (SQLException e) {
            return List.of();
        }
    }

    public List<AdminCourseDAO.ExpertOption> getExperts() {
        try {
            return courseDAO.findExperts();
        } catch (SQLException e) {
            return List.of();
        }
    }

    /**
     * Admin tạo khóa học mới với trạng thái DRAFT gửi cho Expert thêm nội dung.
     * Thumbnail được tải lên từ máy dưới dạng byte[] (dạng avatar).
     */
    public long createCourse(String title, String categoryIdParam, String priceParam,
                             byte[] thumbnailData, String thumbnailType, String description, String expertIdParam,
                             String moduleTitle, String lessonTitle) throws UserServiceException, SQLException {
        title = trim(title);
        if (title.isEmpty()) {
            throw new UserServiceException("Tên khóa học (Course Title) không được để trống.");
        }
        if (title.length() > 200) {
            throw new UserServiceException("Tên khóa học không được vượt quá 200 ký tự.");
        }

        Long categoryId = parseId(categoryIdParam);
        if (categoryId == null || categoryId <= 0) {
            throw new UserServiceException("Vui lòng chọn danh mục (Category) khóa học.");
        }

        double price = 0.0;
        String priceStr = trim(priceParam);
        if (!priceStr.isEmpty()) {
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                throw new UserServiceException("Giá khóa học (Price) phải là số thực (double) hợp lệ.");
            }
        }
        if (price < 0) {
            throw new UserServiceException("Giá khóa học (Price) không được là số âm.");
        }

        validateThumbnail(thumbnailData, thumbnailType);

        Long expertId = parseId(expertIdParam);
        if (expertId == null || expertId <= 0) {
            List<AdminCourseDAO.ExpertOption> experts = getExperts();
            if (!experts.isEmpty()) {
                expertId = experts.get(0).userId();
            } else {
                expertId = 3L; // Fallback default expert
            }
        }

        return courseDAO.createCourse(title, categoryId, price, thumbnailData, thumbnailType, description, expertId, moduleTitle, lessonTitle);
    }

    /**
     * Cập nhật thông tin chi tiết của khóa học từ màn hình Course Detail.
     */
    public void updateCourse(String idParam, String title, String categoryIdParam, String priceParam,
                             byte[] thumbnailData, String thumbnailType, String description, String expertIdParam)
            throws UserServiceException, SQLException {
        Long courseId = requireId(idParam);

        title = trim(title);
        if (title.isEmpty()) {
            throw new UserServiceException("Tên khóa học (Course Title) không được để trống.");
        }
        if (title.length() > 200) {
            throw new UserServiceException("Tên khóa học không được vượt quá 200 ký tự.");
        }

        Long categoryId = parseId(categoryIdParam);
        if (categoryId == null || categoryId <= 0) {
            throw new UserServiceException("Vui lòng chọn danh mục (Category) khóa học.");
        }

        double price = 0.0;
        String priceStr = trim(priceParam);
        if (!priceStr.isEmpty()) {
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                throw new UserServiceException("Giá khóa học (Price) phải là số thực (double) hợp lệ.");
            }
        }
        if (price < 0) {
            throw new UserServiceException("Giá khóa học (Price) không được là số âm.");
        }

        validateThumbnail(thumbnailData, thumbnailType);

        Long expertId = parseId(expertIdParam);

        if (!courseDAO.updateCourse(courseId, title, categoryId, price, thumbnailData, thumbnailType, description, expertId)) {
            throw new UserServiceException("Không tìm thấy khóa học để cập nhật.", true);
        }
    }

    public Optional<AdminCourseDAO.ThumbnailFile> getThumbnail(long courseId) throws SQLException {
        return courseDAO.findThumbnail(courseId);
    }

    private void validateThumbnail(byte[] data, String contentType) throws UserServiceException {
        if (data == null || data.length == 0) {
            return;
        }
        if (data.length > 5 * 1024 * 1024) {
            throw new UserServiceException("Dung lượng ảnh đại diện khóa học không được vượt quá 5MB.");
        }
        if (contentType != null && !contentType.startsWith("image/")) {
            throw new UserServiceException("Ảnh đại diện phải thuộc định dạng hình ảnh hợp lệ (JPG, PNG, GIF, WEBP).");
        }
    }

    public long addModule(String courseIdParam, String moduleTitle) throws UserServiceException, SQLException {
        Long courseId = requireId(courseIdParam);
        moduleTitle = trim(moduleTitle);
        if (moduleTitle.isEmpty()) {
            throw new UserServiceException("Tên chương (Module Title) không được để trống.");
        }
        return courseDAO.addModule(courseId, moduleTitle);
    }

    public long addLesson(String courseIdParam, String moduleIdParam, String lessonTitle) throws UserServiceException, SQLException {
        Long courseId = requireId(courseIdParam);
        Long moduleId = parseId(moduleIdParam);
        if (moduleId == null || moduleId <= 0) {
            throw new UserServiceException("Mã chương (Module ID) không hợp lệ.");
        }
        lessonTitle = trim(lessonTitle);
        if (lessonTitle.isEmpty()) {
            throw new UserServiceException("Tên bài học (Lesson Title) không được để trống.");
        }
        return courseDAO.addLesson(courseId, moduleId, lessonTitle);
    }

    public CoursePage searchCourses(String keyword, String categoryParam, String status, String pageParam)
            throws UserServiceException, SQLException {

        keyword = trim(keyword);
        status = trim(status);

        Long categoryId = null;
        if (!trim(categoryParam).isEmpty()) {
            categoryId = parseId(categoryParam);
            if (categoryId == null) {
                throw new UserServiceException("Invalid category ID");
            }
        }
        if (!status.isEmpty() && !VALID_STATUSES.contains(status)) {
            throw new UserServiceException("Invalid status");
        }

        int page = 1;
        try {
            page = Math.max(1, Integer.parseInt(trim(pageParam)));
        } catch (NumberFormatException ignored) {
        }

        int total = courseDAO.count(keyword, categoryId, status);
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }
        List<AdminCourseDAO.CourseRow> rows
                = courseDAO.search(keyword, categoryId, status, (page - 1) * PAGE_SIZE, PAGE_SIZE);

        return new CoursePage(rows, page, totalPages, total);
    }

    public CourseDetail getCourseDetail(String idParam) throws UserServiceException, SQLException {
        Long id = requireId(idParam);
        AdminCourseDAO.CourseRow row = courseDAO.findById(id)
                .orElseThrow(() -> new UserServiceException("Course not found", true));
        return new CourseDetail(row, courseDAO.findModules(id));
    }

    public void updateLessonContent(String courseIdParam, String lessonIdParam,
            String content, String videoUrl) throws UserServiceException, SQLException {
        Long courseId = requireId(courseIdParam);
        Long lessonId = requireId(lessonIdParam);
        if (!lessonDAO.updateContent(courseId, lessonId,
                content == null ? "" : content,
                videoUrl == null || videoUrl.isBlank() ? null : videoUrl.trim())) {
            throw new UserServiceException("Lesson not found", true);
        }
    }

    // =========================
    // STATUS ACTIONS (PUBLISH / DRAFT / REJECT)
    // Publish -> PUBLISHED (hiển thị cho học viên, yêu cầu có ít nhất 1 bài học)
    // Draft   -> DRAFT (chuyển về bản nháp, Expert có thể chỉnh sửa và publish lại)
    // Reject  -> INACTIVE (từ chối, Expert không thể tự publish nữa)
    // =========================
    public StatusUpdateResult updateCourseStatus(String idParam, String targetStatus)
            throws UserServiceException, SQLException {
        Long id = requireId(idParam);
        if (targetStatus == null || !VALID_STATUSES.contains(targetStatus.trim().toUpperCase())) {
            throw new UserServiceException("Invalid target status.");
        }
        String normalizedStatus = targetStatus.trim().toUpperCase();

        AdminCourseDAO.CourseRow row = courseDAO.findById(id)
                .orElseThrow(() -> new UserServiceException("Course not found", true));

        if (normalizedStatus.equals(row.course().getStatus())) {
            throw new UserServiceException("Course is already " + normalizedStatus + ".");
        }

        if (STATUS_PUBLISHED.equals(normalizedStatus) && row.course().getLessonCount() == 0) {
            throw new UserServiceException("Cannot publish a course without any lesson.");
        }

        if (!courseDAO.updateStatus(id, normalizedStatus)) {
            throw new UserServiceException("Could not update course status.");
        }

        String msg = switch (normalizedStatus) {
            case STATUS_PUBLISHED ->
                "Published course \"" + row.course().getTitle() + "\".";
            case STATUS_DRAFT ->
                "Reverted course \"" + row.course().getTitle() + "\" to Draft status.";
            case STATUS_INACTIVE ->
                "Rejected course \"" + row.course().getTitle() + "\" (set to Inactive).";
            default ->
                "Updated course \"" + row.course().getTitle() + "\" status to " + normalizedStatus + ".";
        };

        return new StatusUpdateResult(msg, row.course().getTitle(), normalizedStatus);
    }

    public String changeStatus(String idParam, boolean activate) throws UserServiceException, SQLException {
        return updateCourseStatus(idParam, activate ? STATUS_PUBLISHED : STATUS_INACTIVE).message();
    }

    // =========================
    // HELPERS
    // =========================
    private Long requireId(String idParam) throws UserServiceException {
        Long id = parseId(idParam);
        if (id == null) {
            throw new UserServiceException("Invalid course ID");
        }
        return id;
    }

    private static Long parseId(String value) {
        try {
            long id = Long.parseLong(value.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
