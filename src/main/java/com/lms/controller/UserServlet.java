package com.lms.controller;

import com.lms.dto.UserDetailDTO;
import com.lms.model.User;
import com.lms.service.UserService;
import com.lms.service.UserServiceException;
import com.lms.util.AppConstants;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Controller quản lý user (System Admin).
 * Chỉ đọc request, gọi UserService và forward tới JSP; không chứa nghiệp vụ.
 */
@WebServlet("/admin/users")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = UserService.MAX_AVATAR_BYTES,
        maxRequestSize = UserService.MAX_AVATAR_BYTES + 1024 * 1024
)
public class UserServlet extends HttpServlet {

    private static final String VIEW_LIST = "/WEB-INF/views/admin/user_list.jsp";
    private static final String VIEW_DETAIL = "/WEB-INF/views/admin/user_detail.jsp";
    private static final String VIEW_UPDATE = "/WEB-INF/views/admin/user_update.jsp";
    private static final String VIEW_CREATE = "/WEB-INF/views/admin/user_create.jsp";

    private UserService userService;

    @Override
    public void init() {
        userService = new UserService();
    }

    // =========================
    // GET: chỉ dùng để trả ảnh đại diện
    // =========================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!"avatar".equals(request.getParameter("action"))) {
            doPost(request, response);
            return;
        }

        try {
            Optional<UserService.AvatarFile> avatar = userService.getAvatar(request.getParameter("id"));
            if (avatar.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setContentType(avatar.get().contentType());
            response.setHeader("Cache-Control", "private, max-age=60");
            response.setContentLength(avatar.get().data().length);
            response.getOutputStream().write(avatar.get().data());
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action;
        try {
            action = request.getParameter("action");
        } catch (IllegalStateException e) {
            response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "Avatar must be at most 2MB.");
            return;
        }
        if (action == null || action.isBlank()) {
            action = "list";
        }

        try {
            switch (action) {
                case "list" -> showList(request, response, false);
                case "search" -> showList(request, response, true);
                case "detail" -> showUser(request, response, VIEW_DETAIL);
                case "updateForm" -> showUser(request, response, VIEW_UPDATE);
                case "createForm" -> showCreateForm(request, response);
                case "create" -> createUser(request, response);
                case "update" -> updateUser(request, response);
                case "activate" -> changeStatus(request, response, true);
                case "deactivate" -> changeStatus(request, response, false);
                default -> response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unsupported action");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    // =========================
    // LIST / SEARCH
    // =========================
    private void showList(HttpServletRequest request, HttpServletResponse response,
            boolean useFilters) throws ServletException, IOException {

        String search = useFilters ? request.getParameter("search") : "";
        String roleId = useFilters ? request.getParameter("roleId") : "";
        String status = useFilters ? request.getParameter("status") : "";

        UserService.UserPage page;
        try {
            page = userService.searchUsers(search, roleId, status, request.getParameter("page"));
        } catch (UserServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }

        request.setAttribute("users", page.users());
        request.setAttribute("currentPage", page.currentPage());
        request.setAttribute("totalPages", page.totalPages());
        request.setAttribute("roles", userService.getRoles());
        request.setAttribute("search", search == null ? "" : search.trim());
        request.setAttribute("roleId", roleId == null || roleId.isBlank() ? null : Long.valueOf(roleId.trim()));
        request.setAttribute("status", status == null ? "" : status.trim());
        request.setAttribute("currentUserId", currentUserId(request));

        request.getRequestDispatcher(VIEW_LIST).forward(request, response);
    }

    // =========================
    // DETAIL / UPDATE FORM
    // =========================
    private void showUser(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException, SQLException {
        try {
            forwardUser(request, response, userService.getUser(request.getParameter("id")), view);
        } catch (UserServiceException e) {
            sendError(response, e);
        }
    }

    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("roles", userService.getRoles());
        request.getRequestDispatcher(VIEW_CREATE).forward(request, response);
    }

    // =========================
    // CREATE
    // =========================
    private void createUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        UserService.CreateUserForm form = new UserService.CreateUserForm(
                request.getParameter("fullName"),
                request.getParameter("email"),
                request.getParameter("password"),
                request.getParameter("roleId"),
                request.getParameter("status"),
                request.getParameter("phone"),
                request.getParameter("address"),
                request.getParameter("note"));

        try {
            UserService.Result result = userService.createUser(form, readAvatar(request));
            setResult(request, result);

            // Ghi nhật ký hệ thống
            HttpSession session = request.getSession(false);
            String adminName = "Administrator";
            if (session != null && session.getAttribute(AppConstants.AUTH_USER) instanceof User u && u.getFullName() != null) {
                adminName = u.getFullName();
            }
            new com.lms.dao.AdminDashboardDAO().insertSystemLog(
                    adminName,
                    "CREATE_USER",
                    "Admin " + adminName + " đã tạo tài khoản mới: " + form.email()
            );

            showList(request, response, false);
        } catch (UserServiceException e) {
            request.setAttribute("error", e.getMessage());
            showCreateForm(request, response);
        }
    }

    // =========================
    // UPDATE
    // =========================
    private void updateUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        String userId = request.getParameter("userId");
        UserService.UpdateUserForm form = new UserService.UpdateUserForm(
                userId,
                request.getParameter("roleId"),
                request.getParameter("note"));

        try {
            UserService.Result result = userService.updateUser(form, readAvatar(request));
            setResult(request, result);

            // Ghi nhật ký hệ thống
            HttpSession session = request.getSession(false);
            String adminName = "Administrator";
            if (session != null && session.getAttribute(AppConstants.AUTH_USER) instanceof User u && u.getFullName() != null) {
                adminName = u.getFullName();
            }
            new com.lms.dao.AdminDashboardDAO().insertSystemLog(
                    adminName,
                    "UPDATE_USER",
                    "Admin " + adminName + " đã cập nhật thông tin User ID #" + userId
            );

            showList(request, response, false);
        } catch (UserServiceException e) {
            if (e.isNotFound() || "Invalid user ID".equals(e.getMessage())) {
                sendError(response, e);
                return;
            }
            request.setAttribute("error", e.getMessage());
            try {
                forwardUser(request, response, userService.getUser(userId), VIEW_UPDATE);
            } catch (UserServiceException notFound) {
                sendError(response, notFound);
            }
        }
    }

    // =========================
    // ACTIVE / DEACTIVE
    // =========================
    private void changeStatus(HttpServletRequest request, HttpServletResponse response,
            boolean activate) throws ServletException, IOException, SQLException {
        try {
            setResult(request, userService.changeStatus(
                    request.getParameter("id"), activate, currentUserId(request)));
        } catch (UserServiceException e) {
            if (e.isNotFound()) {
                sendError(response, e);
                return;
            }
            request.setAttribute("errorMessage", e.getMessage());
        }
        // Giữ nguyên bộ lọc + trang hiện tại
        showList(request, response, true);
    }

    // =========================
    // HTTP HELPERS
    // =========================

    /** Đọc file avatar từ multipart request (validate nằm ở service). */
    private UserService.AvatarFile readAvatar(HttpServletRequest request)
            throws IOException, UserServiceException {
        Part part;
        try {
            part = request.getPart("avatar");
        } catch (IllegalStateException e) {
            throw new UserServiceException("Avatar must be at most 2MB.");
        } catch (ServletException e) {
            return null; // không phải multipart -> không có ảnh
        }
        if (part == null || part.getSize() == 0) {
            return null;
        }
        String contentType = part.getContentType() == null ? null : part.getContentType().toLowerCase();
        try (InputStream in = part.getInputStream()) {
            return new UserService.AvatarFile(in.readAllBytes(), contentType);
        }
    }

    private void forwardUser(HttpServletRequest request, HttpServletResponse response,
            User user, String view) throws ServletException, IOException {
        request.setAttribute("user", user);
        request.setAttribute("userDetail", new UserDetailDTO(user));
        request.setAttribute("roles", userService.getRoles());
        request.getRequestDispatcher(view).forward(request, response);
    }

    private void setResult(HttpServletRequest request, UserService.Result result) {
        request.setAttribute("successMessage", result.message());
        if (result.warning() != null) {
            request.setAttribute("warningMessage", result.warning());
        }
    }

    private void sendError(HttpServletResponse response, UserServiceException e) throws IOException {
        response.sendError(e.isNotFound()
                ? HttpServletResponse.SC_NOT_FOUND
                : HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
    }

    private Long currentUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object authUser = session.getAttribute(AppConstants.AUTH_USER);
        return authUser instanceof User u ? u.getUserId() : null;
    }
}
