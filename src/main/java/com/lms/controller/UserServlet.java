package com.lms.controller;

import com.lms.dao.UserDAO;
import com.lms.dto.UserDetailDTO;
import com.lms.model.Role;
import com.lms.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@WebServlet("/admin/users")
public class UserServlet extends HttpServlet {

    private UserDAO userDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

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
                    showUserDetail(request, response);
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

        if (!status.isEmpty()
                && !status.equals("ACTIVE")
                && !status.equals("INACTIVE")
                && !status.equals("LOCKED")) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid status"
            );
            return;
        }

        showUserList(request, response, search, roleId, status);
    }

    // =========================
    // USER DETAIL
    // =========================
    private void showUserDetail(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        String idParam = request.getParameter("id");

        long id;

        try {
            id = Long.parseLong(idParam);
            if (id <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid user ID"
            );
            return;
        }

        Optional<User> optionalUser = userDAO.findById(id);

        if (optionalUser.isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "User not found"
            );
            return;
        }

        User user = optionalUser.get();

        UserDetailDTO userDetail = new UserDetailDTO(user);

        request.setAttribute("user", user);
        request.setAttribute("userDetail", userDetail);
        request.setAttribute("roles", userDAO.findAllRoles());

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/user_detail.jsp"
        ).forward(request, response);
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

        // Validate required fields
        if (fullName.isBlank()
                || email.isBlank()
                || password == null
                || password.isBlank()
                || roleParam == null
                || roleParam.isBlank()) {

            forwardCreateError(
                    request, response,
                    "Please fill in all required fields."
            );
            return;
        }

        // Validate email
        if (!isValidEmail(email)) {
            forwardCreateError(
                    request, response,
                    "Invalid email address."
            );
            return;
        }

        // Validate role
        Long roleId;

        try {
            roleId = Long.parseLong(roleParam);

            if (roleId <= 0 || !isValidRole(roleId)) {
                forwardCreateError(
                        request, response,
                        "Please select a valid role."
                );
                return;
            }
        } catch (NumberFormatException e) {
            forwardCreateError(
                    request, response,
                    "Invalid role."
            );
            return;
        }

        // Validate duplicate email
        if (userDAO.existsByEmail(email)) {
            forwardCreateError(
                    request, response,
                    "Email already exists."
            );
            return;
        }

        // Default status
        if (status.isBlank()) {
            status = "ACTIVE";
        }

        if (!isValidStatus(status)) {
            forwardCreateError(
                    request, response,
                    "Invalid account status."
            );
            return;
        }

        // Create user model
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);
        user.setRoleId(roleId);
        user.setStatus(status);

        // Insert into database
        boolean created = userDAO.insert(user);

        if (created) {
            request.setAttribute(
                    "successMessage",
                    "User created successfully."
            );

            showUserList(request, response, "", null, "");
        } else {
            forwardCreateError(
                    request, response,
                    "Could not create user. Please try again."
            );
        }
    }

    // =========================
    // UPDATE USER
    // =========================
    private void updateUser(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        String idParam = request.getParameter("userId");
        String fullName = trim(request.getParameter("fullName"));
        String email = trim(request.getParameter("email"));
        String roleParam = request.getParameter("roleId");
        String status = trim(request.getParameter("status"));

        long userId;
        long roleId;

        try {
            userId = Long.parseLong(idParam);
            roleId = Long.parseLong(roleParam);

            if (userId <= 0 || roleId <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid user or role ID"
            );
            return;
        }

        Optional<User> existingUser = userDAO.findById(userId);

        if (existingUser.isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "User not found"
            );
            return;
        }

        if (fullName.isBlank() || email.isBlank()) {
            forwardDetailError(
                    request, response, userId,
                    "Full name and email are required."
            );
            return;
        }

        if (!isValidEmail(email)) {
            forwardDetailError(
                    request, response, userId,
                    "Invalid email address."
            );
            return;
        }

        if (!isValidRole(roleId)) {
            forwardDetailError(
                    request, response, userId,
                    "Invalid role."
            );
            return;
        }

        if (!isValidStatus(status)) {
            forwardDetailError(
                    request, response, userId,
                    "Invalid account status."
            );
            return;
        }

        if (userDAO.existsByEmailExceptId(email, userId)) {
            forwardDetailError(
                    request, response, userId,
                    "Email already exists."
            );
            return;
        }

        User user = existingUser.get();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setRoleId(roleId);
        user.setStatus(status);

        if (userDAO.updateUser(user)) {
            request.setAttribute(
                    "successMessage",
                    "User updated successfully."
            );

            showUserList(request, response, "", null, "");
        } else {
            forwardDetailError(
                    request, response, userId,
                    "Could not update user."
            );
        }
    }

    // =========================
    // VALIDATION
    // =========================
    private boolean isValidEmail(String email) {
        return email != null
                && email.matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
                );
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
                .anyMatch(role
                        -> role.getRoleId() != null
                && role.getRoleId().equals(roleId)
                );
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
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

    private void forwardDetailError(
            HttpServletRequest request,
            HttpServletResponse response,
            long userId,
            String message)
            throws ServletException, IOException, SQLException {

        Optional<User> optionalUser = userDAO.findById(userId);

        if (optionalUser.isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "User not found"
            );
            return;
        }

        User user = optionalUser.get();

        request.setAttribute("user", user);
        request.setAttribute("userDetail", new UserDetailDTO(user));
        request.setAttribute("roles", userDAO.findAllRoles());
        request.setAttribute("error", message);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/user_detail.jsp"
        ).forward(request, response);
    }
}
