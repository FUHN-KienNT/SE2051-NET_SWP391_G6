package com.lms.controller;

import com.lms.dao.UserDAO;
import com.lms.dto.UserDetailDTO;
import com.lms.model.Role;
import com.lms.model.User;
import com.lms.service.SmtpEmailSender;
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
import java.util.List;
import java.util.Optional;
import java.util.Set;

@WebServlet("/admin/users")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = UserServlet.MAX_AVATAR_BYTES,
        maxRequestSize = UserServlet.MAX_AVATAR_BYTES + 1024 * 1024
)
public class UserServlet extends HttpServlet {

    static final long MAX_AVATAR_BYTES = 2L * 1024 * 1024; // 2MB
    private static final Set<String> AVATAR_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp");

    /** Trạng thái "deactive": không cho đăng nhập (login chỉ chấp nhận ACTIVE). */
    private static final String DEACTIVATED_STATUS = "LOCKED";

    private UserDAO userDAO;
    private SmtpEmailSender emailSender;

    @Override
    public void init() {
        userDAO = new UserDAO();
        emailSender = new SmtpEmailSender();
    }

    // =========================
    // GET: chỉ dùng để trả ảnh đại diện từ DB
    // =========================
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        if (!"avatar".equals(request.getParameter("action"))) {
            doPost(request, response);
            return;
        }

        try {
            long id = Long.parseLong(request.getParameter("id"));
            Optional<UserDAO.Avatar> avatar = userDAO.findAvatar(id);
            if (avatar.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setContentType(avatar.get().contentType());
            response.setHeader("Cache-Control", "private, max-age=60");
            response.setContentLength(avatar.get().data().length);
            response.getOutputStream().write(avatar.get().data());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID");
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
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
                case "list":
                    showUserList(request, response, "", null, "");
                    break;

                case "search":
                    searchUsers(request, response);
                    break;

                case "detail":
                    showUserPage(request, response, "/WEB-INF/views/admin/user_detail.jsp");
                    break;

                case "updateForm":
                    showUserPage(request, response, "/WEB-INF/views/admin/user_update.jsp");
                    break;

                case "createForm":
                    showCreateForm(request, response);
                    break;

                case "create":
                    createUser(request, response);
                    break;

                case "update":
                    updateUser(request, response);
                    break;

                case "activate":
                    changeStatus(request, response, "ACTIVE");
                    break;

                case "deactivate":
                    changeStatus(request, response, DEACTIVATED_STATUS);
                    break;

                default:
                    response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Unsupported action"
                    );
            }
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    // =========================
    // USER LIST
    // =========================
    private void showUserList(HttpServletRequest request,
            HttpServletResponse response,
            String search,
            Long roleId,
            String status)
            throws ServletException, IOException {

        int page = 1;
        int limit = 10;

        String pageParam = request.getParameter("page");
        if (pageParam != null && !pageParam.isBlank()) {
            try {
                page = Integer.parseInt(pageParam);
                if (page < 1) {
                    page = 1;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        int offset = (page - 1) * limit;

        List<User> users = userDAO.searchUsers(
                search, roleId, status, offset, limit
        );

        int totalUsers = userDAO.countSearchUsers(search, roleId, status);
        int totalPages = (int) Math.ceil((double) totalUsers / limit);

        List<Role> roles = userDAO.findAllRoles();

        request.setAttribute("users", users);
        request.setAttribute("roles", roles);
        request.setAttribute("search", search);
        request.setAttribute("roleId", roleId);
        request.setAttribute("status", status);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("currentUserId", currentUserId(request));

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/user_list.jsp"
        ).forward(request, response);
    }

    // =========================
    // SEARCH AND FILTER
    // =========================
    private void searchUsers(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String search = request.getParameter("search");
        String roleParam = request.getParameter("roleId");
        String status = request.getParameter("status");

        search = search == null ? "" : search.trim();
        roleParam = roleParam == null ? "" : roleParam.trim();
        status = status == null ? "" : status.trim();

        Long roleId = null;

        if (!roleParam.isEmpty()) {
            try {
                roleId = Long.parseLong(roleParam);
                if (roleId <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid role ID"
                );
                return;
            }
        }

        if (!status.isEmpty() && !isValidStatus(status)) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid status"
            );
            return;
        }

        showUserList(request, response, search, roleId, status);
    }

    // =========================
    // USER DETAIL / UPDATE FORM
    // =========================
    private void showUserPage(HttpServletRequest request,
            HttpServletResponse response,
            String view)
            throws ServletException, IOException, SQLException {

        Long id = parseId(request.getParameter("id"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID");
            return;
        }

        Optional<User> optionalUser = userDAO.findById(id);

        if (optionalUser.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found");
            return;
        }

        User user = optionalUser.get();

        request.setAttribute("user", user);
        request.setAttribute("userDetail", new UserDetailDTO(user));
        request.setAttribute("roles", userDAO.findAllRoles());

        request.getRequestDispatcher(view).forward(request, response);
    }

    // =========================
    // CREATE FORM
    // =========================
    private void showCreateForm(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("roles", userDAO.findAllRoles());

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/user_create.jsp"
        ).forward(request, response);
    }

    // =========================
    // CREATE USER
    // =========================
    private void createUser(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        String fullName = trim(request.getParameter("fullName"));
        String email = trim(request.getParameter("email"));
        String password = request.getParameter("password");
        String roleParam = request.getParameter("roleId");
        String status = trim(request.getParameter("status"));
        String phone = trim(request.getParameter("phone"));
        String address = trim(request.getParameter("address"));
        String note = trim(request.getParameter("note"));

        // Validate required fields
        if (fullName.isBlank()
                || email.isBlank()
                || password == null
                || password.isBlank()
                || roleParam == null
                || roleParam.isBlank()) {

            forwardCreateError(request, response, "Please fill in all required fields.");
            return;
        }

        if (!isValidEmail(email)) {
            forwardCreateError(request, response, "Invalid email address.");
            return;
        }

        if (!phone.isEmpty() && !isValidPhone(phone)) {
            forwardCreateError(request, response,
                    "Invalid phone number (10-11 digits, starting with 0).");
            return;
        }

        Long roleId = parseId(roleParam);
        if (roleId == null || !isValidRole(roleId)) {
            forwardCreateError(request, response, "Please select a valid role.");
            return;
        }

        if (userDAO.existsByEmail(email)) {
            forwardCreateError(request, response, "Email already exists.");
            return;
        }

        if (status.isBlank()) {
            status = "ACTIVE";
        }

        if (!isValidStatus(status)) {
            forwardCreateError(request, response, "Invalid account status.");
            return;
        }

        AvatarUpload avatar;
        try {
            avatar = readAvatar(request);
        } catch (IllegalArgumentException e) {
            forwardCreateError(request, response, e.getMessage());
            return;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);
        user.setRoleId(roleId);
        user.setStatus(status);
        user.setPhone(emptyToNull(phone));
        user.setAddress(emptyToNull(address));
        user.setNote(emptyToNull(note));

        boolean created = avatar != null
                ? userDAO.insert(user, avatar.data(), avatar.contentType())
                : userDAO.insert(user);

        if (!created) {
            forwardCreateError(request, response, "Could not create user. Please try again.");
            return;
        }

        // Gửi thông tin tài khoản về email người dùng
        try {
            emailSender.sendAccountCreated(email, fullName, email, password, roleName(roleId));
            request.setAttribute("successMessage",
                    "User created successfully. Account information has been sent to " + email + ".");
        } catch (Exception e) {
            log("Could not send account email to " + email, e);
            request.setAttribute("successMessage", "User created successfully.");
            request.setAttribute("warningMessage",
                    "Could not send account email: " + e.getMessage());
        }

        showUserList(request, response, "", null, "");
    }

    // =========================
    // UPDATE USER
    // Không cho sửa: id, full name, email, phone.
    // Cho sửa: role (radio), address, note, avatar.
    // =========================
    private void updateUser(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        Long userId = parseId(request.getParameter("userId"));
        Long roleId = parseId(request.getParameter("roleId"));
        String address = trim(request.getParameter("address"));
        String note = trim(request.getParameter("note"));

        if (userId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID");
            return;
        }

        Optional<User> existingUser = userDAO.findById(userId);

        if (existingUser.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found");
            return;
        }

        if (roleId == null || !isValidRole(roleId)) {
            forwardUpdateError(request, response, userId, "Please select a valid role.");
            return;
        }

        if (address.length() > 255) {
            forwardUpdateError(request, response, userId, "Address must be at most 255 characters.");
            return;
        }

        AvatarUpload avatar;
        try {
            avatar = readAvatar(request);
        } catch (IllegalArgumentException e) {
            forwardUpdateError(request, response, userId, e.getMessage());
            return;
        }

        User user = existingUser.get();
        user.setRoleId(roleId);
        user.setAddress(emptyToNull(address));
        user.setNote(emptyToNull(note));

        if (!userDAO.updateUser(user)) {
            forwardUpdateError(request, response, userId, "Could not update user.");
            return;
        }

        if (avatar != null) {
            userDAO.updateAvatar(userId, avatar.data(), avatar.contentType());
        }

        // Gửi thông báo cập nhật về email người dùng
        String details = "Full name: " + user.getFullName() + "\n"
                + "Email: " + user.getEmail() + "\n"
                + "Phone: " + nullToDash(user.getPhone()) + "\n"
                + "Role: " + roleName(roleId) + "\n"
                + "Address: " + nullToDash(user.getAddress()) + "\n"
                + "Note: " + nullToDash(user.getNote())
                + (avatar != null ? "\nYour avatar has been changed." : "");
        try {
            emailSender.sendAccountUpdated(user.getEmail(), user.getFullName(), details);
            request.setAttribute("successMessage",
                    "User updated successfully. A notification has been sent to " + user.getEmail() + ".");
        } catch (Exception e) {
            log("Could not send update email to " + user.getEmail(), e);
            request.setAttribute("successMessage", "User updated successfully.");
            request.setAttribute("warningMessage",
                    "Could not send notification email: " + e.getMessage());
        }

        showUserList(request, response, "", null, "");
    }

    // =========================
    // ACTIVE / DEACTIVE
    // =========================
    private void changeStatus(HttpServletRequest request,
            HttpServletResponse response,
            String newStatus)
            throws ServletException, IOException, SQLException {

        Long userId = parseId(request.getParameter("id"));
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID");
            return;
        }

        Optional<User> user = userDAO.findById(userId);
        if (user.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found");
            return;
        }

        if (userId.equals(currentUserId(request)) && !"ACTIVE".equals(newStatus)) {
            request.setAttribute("errorMessage", "You cannot deactivate your own account.");
        } else if (userDAO.updateStatus(userId, newStatus)) {
            request.setAttribute("successMessage",
                    ("ACTIVE".equals(newStatus) ? "Activated" : "Deactivated")
                    + " account " + user.get().getEmail() + ".");
        } else {
            request.setAttribute("errorMessage", "Could not change account status.");
        }

        // Giữ nguyên bộ lọc + trang hiện tại
        searchUsers(request, response);
    }

    // =========================
    // AVATAR UPLOAD
    // =========================
    private record AvatarUpload(byte[] data, String contentType) {
    }

    private AvatarUpload readAvatar(HttpServletRequest request)
            throws IOException, ServletException {
        Part part;
        try {
            part = request.getPart("avatar");
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException("Avatar must be at most 2MB.");
        } catch (ServletException e) {
            // Request không phải multipart -> không có ảnh
            return null;
        }

        if (part == null || part.getSize() == 0) {
            return null;
        }
        if (part.getSize() > MAX_AVATAR_BYTES) {
            throw new IllegalArgumentException("Avatar must be at most 2MB.");
        }
        String contentType = part.getContentType();
        if (contentType == null || !AVATAR_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Avatar must be a JPG, PNG, GIF or WEBP image.");
        }
        try (InputStream in = part.getInputStream()) {
            return new AvatarUpload(in.readAllBytes(), contentType.toLowerCase());
        }
    }

    // =========================
    // VALIDATION / HELPERS
    // =========================
    private boolean isValidEmail(String email) {
        return email != null
                && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("^0\\d{9,10}$");
    }

    private boolean isValidStatus(String status) {
        return "ACTIVE".equals(status)
                || "INACTIVE".equals(status)
                || "LOCKED".equals(status);
    }

    private boolean isValidRole(Long roleId) {
        if (roleId == null) {
            return false;
        }

        return userDAO.findAllRoles().stream()
                .anyMatch(role -> roleId.equals(role.getRoleId()));
    }

    private String roleName(Long roleId) {
        return userDAO.findAllRoles().stream()
                .filter(role -> roleId.equals(role.getRoleId()))
                .map(Role::getRoleName)
                .findFirst()
                .orElse("");
    }

    private Long parseId(String value) {
        try {
            long id = Long.parseLong(value.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }

    private Long currentUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object authUser = session.getAttribute(AppConstants.AUTH_USER);
        return authUser instanceof User u ? u.getUserId() : null;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private String nullToDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    // =========================
    // ERROR FORMS
    // =========================
    private void forwardCreateError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("error", message);
        request.setAttribute("roles", userDAO.findAllRoles());

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/user_create.jsp"
        ).forward(request, response);
    }

    private void forwardUpdateError(
            HttpServletRequest request,
            HttpServletResponse response,
            long userId,
            String message)
            throws ServletException, IOException, SQLException {

        request.setAttribute("error", message);
        Optional<User> optionalUser = userDAO.findById(userId);

        if (optionalUser.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found");
            return;
        }

        User user = optionalUser.get();
        request.setAttribute("user", user);
        request.setAttribute("userDetail", new UserDetailDTO(user));
        request.setAttribute("roles", userDAO.findAllRoles());

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/user_update.jsp"
        ).forward(request, response);
    }
}
