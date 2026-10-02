package com.lms.controller;

import com.lms.dao.UserDAO;
import com.lms.dto.UserDetailDTO;
import com.lms.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/admin/users")
public class UserServlet extends HttpServlet {

    private UserDAO userDAO;

    private static final Set<Long> VALID_ROLES =
            Set.of(1L, 2L, 3L, 4L);

    private static final Set<String> VALID_STATUSES =
            Set.of("ACTIVE", "INACTIVE", "LOCKED");

    @Override
    public void init() {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("detail".equals(action)) {
            try {
                showUserDetail(request, response);
            } catch (SQLException ex) {
                Logger.getLogger(UserServlet.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            try {
                showUserList(request, response);
            } catch (SQLException ex) {
                Logger.getLogger(UserServlet.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    private void showUserList(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        try {
            request.setAttribute("users", userDAO.findAll());

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/user_list.jsp")
                    .forward(request, response);

        } catch (RuntimeException e) {
            throw new ServletException(
                    "Cannot load user list", e);
        }
    }

    private void showUserDetail(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        String idParam = request.getParameter("id");

        Long userId = parseId(idParam);

        if (userId == null) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid user ID");
            return;
        }

        try {
            Optional<User> optionalUser = userDAO.findById(userId);

            if (optionalUser.isEmpty()) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "User not found");
                return;
            }

            UserDetailDTO dto =
                    new UserDetailDTO(optionalUser.get());

            request.setAttribute("userDetail", dto);

            if ("1".equals(request.getParameter("updated"))) {
                request.setAttribute(
                        "successMessage",
                        "User information updated successfully.");
            }

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/user_detail.jsp")
                    .forward(request, response);

        } catch (RuntimeException e) {
            throw new ServletException(
                    "Cannot load user detail", e);
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("update".equals(action)) {
            try {
                updateUser(request, response);
            } catch (SQLException ex) {
                Logger.getLogger(UserServlet.class.getName()).log(Level.SEVERE, null, ex);
            }
        } else {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Unsupported action");
        }
    }

    private void updateUser(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        Long userId = parseId(request.getParameter("userId"));

        String fullName = trim(request.getParameter("fullName"));
        String email = trim(request.getParameter("email"));
        String roleParam = request.getParameter("roleId");
        String status = request.getParameter("status");

        Long roleId = parseId(roleParam);

        UserDetailDTO dto = new UserDetailDTO();

        dto.setUserId(userId);
        dto.setFullName(fullName);
        dto.setEmail(email);
        dto.setRoleId(roleId);
        dto.setStatus(status);

        String error = validateUser(dto);

        if (error != null) {
            forwardWithError(request, response, dto, error);
            return;
        }

        try {
            Optional<User> existing = userDAO.findById(userId);

            if (existing.isEmpty()) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "User not found");
                return;
            }

            if (userDAO.existsByEmailExceptId(email, userId)) {
                forwardWithError(
                        request,
                        response,
                        dto,
                        "This email is already used by another account.");
                return;
            }

            User user = existing.get();

            user.setFullName(fullName);
            user.setEmail(email);
            user.setRoleId(roleId);
            user.setStatus(status);

            boolean updated = userDAO.updateUser(user);

            if (!updated) {
                forwardWithError(
                        request,
                        response,
                        dto,
                        "Unable to update user information.");
                return;
            }

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?action=detail&id="
                    + userId + "&updated=1");

        } catch (RuntimeException e) {
            log("Error updating user", e);

            forwardWithError(
                    request,
                    response,
                    dto,
                    "An error occurred while updating the user.");
        }
    }

    private String validateUser(UserDetailDTO user) {

        if (user.getUserId() == null) {
            return "Invalid user ID.";
        }

        if (user.getFullName() == null
                || user.getFullName().isBlank()) {
            return "Full name is required.";
        }

        if (user.getEmail() == null
                || user.getEmail().isBlank()) {
            return "Email is required.";
        }

        if (!user.getEmail().matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "Invalid email format.";
        }

        if (user.getRoleId() == null
                || !VALID_ROLES.contains(user.getRoleId())) {
            return "Invalid role.";
        }

        if (user.getStatus() == null
                || !VALID_STATUSES.contains(user.getStatus())) {
            return "Invalid account status.";
        }

        return null;
    }

    private void forwardWithError(
            HttpServletRequest request,
            HttpServletResponse response,
            UserDetailDTO dto,
            String message)
            throws ServletException, IOException {

        request.setAttribute("userDetail", dto);
        request.setAttribute("errorMessage", message);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/user_detail.jsp")
                .forward(request, response);
    }

    private Long parseId(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            long id = Long.parseLong(value);
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}