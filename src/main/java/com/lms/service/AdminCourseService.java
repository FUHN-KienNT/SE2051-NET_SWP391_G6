package com.lms.service;

import com.lms.dao.AdminCourseDAO;
import com.lms.model.Setting;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

/**
 * Nghiệp vụ Course Management cho System Admin.
 * Luồng: JSP -> AdminCourseServlet (controller) -> AdminCourseService -> AdminCourseDAO.
 */
public class AdminCourseService {

    public static final int PAGE_SIZE = 10;
    public static final String STATUS_PUBLISHED = "PUBLISHED";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final Set<String> VALID_STATUSES = Set.of("DRAFT", "PUBLISHED", "ARCHIVED", "INACTIVE");

    private final AdminCourseDAO courseDAO;

    public AdminCourseService() {
        this(new AdminCourseDAO());
    }

    public AdminCourseService(AdminCourseDAO courseDAO) {
        this.courseDAO = courseDAO;
    }

    /** Kết quả phân trang. */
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

    /** Dữ liệu trang chi tiết. */
    public record CourseDetail(AdminCourseDAO.CourseRow course, List<AdminCourseDAO.ModuleRow> modules) {
        public AdminCourseDAO.CourseRow getCourse() {
            return course;
        }

        public List<AdminCourseDAO.ModuleRow> getModules() {
            return modules;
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
        List<AdminCourseDAO.CourseRow> rows =
                courseDAO.search(keyword, categoryId, status, (page - 1) * PAGE_SIZE, PAGE_SIZE);

        return new CoursePage(rows, page, totalPages, total);
    }

    public CourseDetail getCourseDetail(String idParam) throws UserServiceException, SQLException {
        Long id = requireId(idParam);
        AdminCourseDAO.CourseRow row = courseDAO.findById(id)
                .orElseThrow(() -> new UserServiceException("Course not found", true));
        return new CourseDetail(row, courseDAO.findModules(id));
    }

    // =========================
    // ACTIVE / DEACTIVE
    // Active  -> PUBLISHED (hiển thị cho học viên)
    // Deactive -> INACTIVE (ẩn khỏi danh sách công khai)
    // =========================

    public String changeStatus(String idParam, boolean activate) throws UserServiceException, SQLException {
        Long id = requireId(idParam);
        AdminCourseDAO.CourseRow row = courseDAO.findById(id)
                .orElseThrow(() -> new UserServiceException("Course not found", true));

        String newStatus = activate ? STATUS_PUBLISHED : STATUS_INACTIVE;
        if (newStatus.equals(row.course().getStatus())) {
            throw new UserServiceException("Course is already " + newStatus + ".");
        }
        if (activate && row.course().getLessonCount() == 0) {
            throw new UserServiceException("Cannot publish a course without any lesson.");
        }
        if (!courseDAO.updateStatus(id, newStatus)) {
            throw new UserServiceException("Could not change course status.");
        }
        return (activate ? "Published" : "Deactivated") + " course \"" + row.course().getTitle() + "\".";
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
