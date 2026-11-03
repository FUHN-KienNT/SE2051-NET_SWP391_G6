package com.lms.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.lms.model.Course;
import com.lms.model.Setting;
import com.lms.service.AdminCourseService;
import com.lms.service.UserServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Controller quản lý Course dành cho System Admin. Điều hướng request, gọi
 * AdminCourseService và forward tới JSP; không chứa nghiệp vụ.
 */
@WebServlet("/admin/courses")
public class CourseServlet extends HttpServlet {

    private static final String VIEW_LIST = "/WEB-INF/views/admin/course_list.jsp";
    private static final String VIEW_DETAIL = "/WEB-INF/views/admin/course_detail.jsp";

    private AdminCourseService courseService;

    @Override
    public void init() {
        courseService = new AdminCourseService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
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
                case "detail" ->
                    showDetail(request, response);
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
    // DETAIL
    // =========================
    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        try {
            AdminCourseService.CourseDetail detail = courseService.getCourseDetail(request.getParameter("id"));
            request.setAttribute("courseDetail", detail);
            request.setAttribute("courseRow", detail.course());
            request.setAttribute("course", detail.course().course());
            request.setAttribute("modules", detail.modules());
            request.getRequestDispatcher(VIEW_DETAIL).forward(request, response);
        } catch (UserServiceException e) {
            sendError(response, e);
        }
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
}
