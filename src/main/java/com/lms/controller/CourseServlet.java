package com.lms.controller;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.lms.dao.AdminCourseDAO;
import com.lms.model.Course;
import com.lms.model.Setting;
import com.lms.service.AdminCourseService;
import com.lms.service.UserServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

/**
 * Controller quản lý Course dành cho System Admin. Điều hướng request, gọi
 * AdminCourseService và forward tới JSP; không chứa nghiệp vụ.
 */
@WebServlet(name = "CourseServlet", urlPatterns = {"/admin/courses", "/course-thumbnail"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class CourseServlet extends HttpServlet {

    private static final String VIEW_LIST = "/WEB-INF/views/admin/course_list.jsp";
    private static final String VIEW_DETAIL = "/WEB-INF/views/admin/course_detail.jsp";
    private static final String VIEW_CREATE = "/WEB-INF/views/admin/course_create.jsp";

    private AdminCourseService courseService;

    @Override
    public void init() {
        courseService = new AdminCourseService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String servletPath = request.getServletPath();
        String action = request.getParameter("action");
        if ("/course-thumbnail".equals(servletPath) || "thumbnail".equals(action)) {
            serveThumbnail(request, response);
            return;
        }
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "list";
        }

        try {
            switch (action) {
                case "list" ->
                    showList(request, response, false);
                case "search" ->
                    showList(request, response, true);
                case "createForm" ->
                    showCreateForm(request, response);
                case "create" ->
                    createCourse(request, response);
                case "detail" ->
                    showDetail(request, response);
                case "updateCourse", "update" ->
                    updateCourse(request, response);
                case "addModule" ->
                    addModule(request, response);
                case "addLesson" ->
                    addLesson(request, response);
                case "saveLesson" ->
                    saveLesson(request, response);
                case "publish" ->
                    handleStatusUpdate(request, response, AdminCourseService.STATUS_PUBLISHED);
                case "draft" ->
                    handleStatusUpdate(request, response, AdminCourseService.STATUS_DRAFT);
                case "reject" ->
                    handleStatusUpdate(request, response, AdminCourseService.STATUS_INACTIVE);
                case "activate" ->
                    handleStatusUpdate(request, response, AdminCourseService.STATUS_PUBLISHED);
                case "deactivate" ->
                    handleStatusUpdate(request, response, AdminCourseService.STATUS_INACTIVE);
                default ->
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unsupported action");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    // =========================
    // LIST / SEARCH
    // =========================
    private void showList(HttpServletRequest request, HttpServletResponse response,
            boolean useFilters) throws ServletException, IOException, SQLException {

        String search = useFilters ? getSearchKeyword(request) : "";
        String categoryId = useFilters ? request.getParameter("categoryId") : "";
        String status = useFilters ? request.getParameter("status") : "";

        AdminCourseService.CoursePage page;
        try {
            page = courseService.searchCourses(search, categoryId, status, request.getParameter("page"));
        } catch (UserServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }

        List<Setting> categories = courseService.getCategories();

        request.setAttribute("courses", page.courses());
        request.setAttribute("currentPage", page.currentPage());
        request.setAttribute("totalPages", page.totalPages());
        request.setAttribute("totalCourses", page.totalCourses());
        request.setAttribute("pageSize", AdminCourseService.PAGE_SIZE);
        request.setAttribute("categories", categories);
        request.setAttribute("search", search == null ? "" : search.trim());
        request.setAttribute("categoryId", parseLongOrNull(categoryId));
        request.setAttribute("status", status == null ? "" : status.trim());

        request.getRequestDispatcher(VIEW_LIST).forward(request, response);
    }

    // =========================
    // CREATE / DETAIL / UPDATE
    // =========================
    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("categories", courseService.getCategories());
        request.setAttribute("experts", courseService.getExperts());
        request.getRequestDispatcher(VIEW_CREATE).forward(request, response);
    }

    private void createCourse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String title = request.getParameter("title");
        String categoryId = request.getParameter("categoryId");
        String price = request.getParameter("price");
        String description = request.getParameter("description");
        String expertId = request.getParameter("expertId");
        String moduleTitle = request.getParameter("moduleTitle");
        String lessonTitle = request.getParameter("lessonTitle");

        ThumbnailUpload upload;
        try {
            upload = readThumbnail(request);
        } catch (ServletException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("title", title);
            request.setAttribute("categoryId", categoryId);
            request.setAttribute("price", price);
            request.setAttribute("description", description);
            request.setAttribute("expertId", expertId);
            request.setAttribute("moduleTitle", moduleTitle);
            request.setAttribute("lessonTitle", lessonTitle);
            showCreateForm(request, response);
            return;
        }

        byte[] thumbData = upload != null ? upload.data() : null;
        String thumbType = upload != null ? upload.contentType() : null;

        try {
            long newCourseId = courseService.createCourse(title, categoryId, price, thumbData, thumbType,
                    description, expertId, moduleTitle, lessonTitle);

            String adminName = currentAdminName(request);
            new com.lms.dao.AdminDashboardDAO().insertSystemLog(
                    adminName,
                    "CREATE_COURSE",
                    "Admin " + adminName + " đã tạo khóa học mới \"" + title + "\" (ID #" + newCourseId + ") và gửi cho Expert để bổ sung nội dung."
            );

            request.setAttribute("successMessage", "Tạo khóa học mới thành công (trạng thái DRAFT) và đã gửi cho Giảng viên (Expert) để thêm nội dung.");
            request.setAttribute("id", String.valueOf(newCourseId));
            // Cập nhật parameter "id" cho request để showDetail load đúng khóa học vừa tạo
            AdminCourseService.CourseDetail detail = courseService.getCourseDetail(String.valueOf(newCourseId));
            request.setAttribute("courseDetail", detail);
            request.setAttribute("courseRow", detail.course());
            request.setAttribute("course", detail.course().course());
            request.setAttribute("modules", detail.modules());
            request.setAttribute("categories", courseService.getCategories());
            request.setAttribute("experts", courseService.getExperts());
            request.getRequestDispatcher(VIEW_DETAIL).forward(request, response);
        } catch (UserServiceException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("title", title);
            request.setAttribute("categoryId", categoryId);
            request.setAttribute("price", price);
            request.setAttribute("description", description);
            request.setAttribute("expertId", expertId);
            request.setAttribute("moduleTitle", moduleTitle);
            request.setAttribute("lessonTitle", lessonTitle);
            showCreateForm(request, response);
        }
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        try {
            String id = request.getParameter("id");
            if (id == null || id.isBlank()) {
                id = (String) request.getAttribute("id");
            }
            AdminCourseService.CourseDetail detail = courseService.getCourseDetail(id);
            request.setAttribute("courseDetail", detail);
            request.setAttribute("courseRow", detail.course());
            request.setAttribute("course", detail.course().course());
            request.setAttribute("modules", detail.modules());
            request.setAttribute("categories", courseService.getCategories());
            request.setAttribute("experts", courseService.getExperts());
            request.getRequestDispatcher(VIEW_DETAIL).forward(request, response);
        } catch (UserServiceException e) {
            sendError(response, e);
        }
    }

    private void updateCourse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String courseId = request.getParameter("id");
        String title = request.getParameter("title");
        String categoryId = request.getParameter("categoryId");
        String price = request.getParameter("price");
        String description = request.getParameter("description");
        String expertId = request.getParameter("expertId");

        ThumbnailUpload upload;
        try {
            upload = readThumbnail(request);
        } catch (ServletException e) {
            request.setAttribute("errorMessage", e.getMessage());
            showDetail(request, response);
            return;
        }

        byte[] thumbData = upload != null ? upload.data() : null;
        String thumbType = upload != null ? upload.contentType() : null;

        try {
            courseService.updateCourse(courseId, title, categoryId, price, thumbData, thumbType, description, expertId);
            String adminName = currentAdminName(request);
            new com.lms.dao.AdminDashboardDAO().insertSystemLog(
                    adminName,
                    "UPDATE_COURSE",
                    "Admin " + adminName + " đã cập nhật thông tin khóa học \"" + title + "\" (ID #" + courseId + ")"
            );
            request.setAttribute("successMessage", "Cập nhật thông tin khóa học thành công.");
        } catch (UserServiceException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        showDetail(request, response);
    }

    private void addModule(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String courseId = request.getParameter("id");
        String moduleTitle = request.getParameter("moduleTitle");
        try {
            courseService.addModule(courseId, moduleTitle);
            request.setAttribute("successMessage", "Thêm chương mới thành công.");
        } catch (UserServiceException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        showDetail(request, response);
    }

    private void addLesson(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String courseId = request.getParameter("id");
        String moduleId = request.getParameter("moduleId");
        String lessonTitle = request.getParameter("lessonTitle");
        try {
            courseService.addLesson(courseId, moduleId, lessonTitle);
            request.setAttribute("successMessage", "Thêm bài học mới thành công.");
        } catch (UserServiceException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        showDetail(request, response);
    }

    private void saveLesson(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String courseId = request.getParameter("id");
        try {
            courseService.updateLessonContent(courseId, request.getParameter("lessonId"),
                    request.getParameter("content"), request.getParameter("videoUrl"));
            request.setAttribute("successMessage", "Lesson content saved.");
        } catch (UserServiceException e) {
            if (e.isNotFound()) {
                sendError(response, e);
                return;
            }
            request.setAttribute("errorMessage", e.getMessage());
        }
        showDetail(request, response);
    }

    // =========================
    // STATUS ACTIONS (PUBLISH / DRAFT / REJECT)
    // =========================
    private void handleStatusUpdate(HttpServletRequest request, HttpServletResponse response,
            String targetStatus) throws ServletException, IOException, SQLException {
        String courseIdParam = request.getParameter("id");
        try {
            AdminCourseService.StatusUpdateResult result = courseService.updateCourseStatus(courseIdParam, targetStatus);
            request.setAttribute("successMessage", result.message());

            // Ghi nhật ký hệ thống
            String adminName = currentAdminName(request);
            String actionType;
            String desc;
            switch (targetStatus) {
                case AdminCourseService.STATUS_PUBLISHED -> {
                    actionType = "PUBLISH_COURSE";
                    desc = "Admin " + adminName + " đã xuất bản (publish) khóa học \"" + result.courseTitle() + "\" (ID #" + courseIdParam + ")";
                }
                case AdminCourseService.STATUS_DRAFT -> {
                    actionType = "DRAFT_COURSE";
                    desc = "Admin " + adminName + " đã chuyển khóa học \"" + result.courseTitle() + "\" (ID #" + courseIdParam + ") về trạng thái Draft";
                }
                case AdminCourseService.STATUS_INACTIVE -> {
                    actionType = "REJECT_COURSE";
                    desc = "Admin " + adminName + " đã từ chối (reject) khóa học \"" + result.courseTitle() + "\" (ID #" + courseIdParam + ")";
                }
                default -> {
                    actionType = "UPDATE_COURSE_STATUS";
                    desc = "Admin " + adminName + " đã cập nhật khóa học \"" + result.courseTitle() + "\" (ID #" + courseIdParam + ") sang " + targetStatus;
                }
            }
            new com.lms.dao.AdminDashboardDAO().insertSystemLog(adminName, actionType, desc);

        } catch (UserServiceException e) {
            if (e.isNotFound()) {
                sendError(response, e);
                return;
            }
            request.setAttribute("errorMessage", e.getMessage());
        }

        // Nếu thao tác được kích hoạt từ trang chi tiết thì tải lại trang chi tiết
        if ("detail".equals(request.getParameter("from"))) {
            showDetail(request, response);
            return;
        }

        // Giữ nguyên bộ lọc + trang hiện tại
        showList(request, response, true);
    }

    // =========================
    // HELPERS
    // =========================
    private String getSearchKeyword(HttpServletRequest request) {
        String search = request.getParameter("search");
        if (search == null || search.isBlank()) {
            search = request.getParameter("keyword");
        }
        return search == null ? "" : search.trim();
    }

    private Long parseLongOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void sendError(HttpServletResponse response, UserServiceException e) throws IOException {
        response.sendError(e.isNotFound()
                ? HttpServletResponse.SC_NOT_FOUND
                : HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
    }

    private String currentAdminName(HttpServletRequest request) {
        jakarta.servlet.http.HttpSession session = request.getSession(false);
        if (session != null) {
            Object authUser = session.getAttribute(com.lms.util.AppConstants.AUTH_USER);
            if (authUser instanceof Course == false && authUser instanceof com.lms.model.User u && u.getFullName() != null && !u.getFullName().isBlank()) {
                return u.getFullName();
            }
            Object userObj = session.getAttribute("user");
            if (userObj instanceof com.lms.model.User u && u.getFullName() != null && !u.getFullName().isBlank()) {
                return u.getFullName();
            }
        }
        return "Administrator";
    }

    private static record ThumbnailUpload(byte[] data, String contentType) {}

    private ThumbnailUpload readThumbnail(HttpServletRequest request) throws IOException, ServletException {
        Part part;
        try {
            part = request.getPart("thumbnail");
        } catch (IllegalStateException e) {
            throw new ServletException("Dung lượng ảnh đại diện khóa học không được vượt quá 5MB.");
        } catch (ServletException e) {
            return null; // Không phải multipart hoặc không có part
        }
        if (part == null || part.getSize() == 0) {
            return null;
        }
        String contentType = part.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new ServletException("File tải lên phải là hình ảnh (JPG, PNG, GIF, WEBP).");
        }
        try (InputStream in = part.getInputStream()) {
            return new ThumbnailUpload(in.readAllBytes(), contentType.toLowerCase());
        }
    }

    private void serveThumbnail(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Course ID is required");
            return;
        }
        try {
            long courseId = Long.parseLong(idParam.trim());
            Optional<AdminCourseDAO.ThumbnailFile> thumb = courseService.getThumbnail(courseId);
            if (thumb.isPresent()) {
                response.setContentType(thumb.get().contentType() != null ? thumb.get().contentType() : "image/jpeg");
                response.setHeader("Cache-Control", "public, max-age=86400");
                response.setContentLength(thumb.get().data().length);
                response.getOutputStream().write(thumb.get().data());
                return;
            }

            // Fallback nếu course có thumbnail dạng link URL/assets cũ
            AdminCourseService.CourseDetail detail = courseService.getCourseDetail(String.valueOf(courseId));
            if (detail != null && detail.course() != null && detail.course().course() != null) {
                String legacyThumb = detail.course().course().getThumbnail();
                if (legacyThumb != null && !legacyThumb.isBlank() && !legacyThumb.contains("course-thumbnail")) {
                    if (legacyThumb.startsWith("http://") || legacyThumb.startsWith("https://")) {
                        response.sendRedirect(legacyThumb);
                    } else {
                        response.sendRedirect(request.getContextPath() + "/" + legacyThumb);
                    }
                    return;
                }
            }
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
