package com.lms.controller;

import com.lms.dao.UserDAO;
import com.lms.model.User;
import com.lms.model.Role;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/admin/users")
public class UserServlet extends HttpServlet {

    private UserDAO userDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
    }

// GET: chỉ tải trang và điều hướng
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
            return;
        }

        if ("create".equals(action)) {
            List<Role> roles = userDAO.findAllRoles();
            request.setAttribute("roles", roles);

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/user_create.jsp")
                    .forward(request, response);
            return;
        }

        // Mặc định mở danh sách user
        showUserList(request, response, "", null, "");
    }

// POST: xử lý search, filter và tạo user
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("search".equals(action)) {
            String search = request.getParameter("search");
            String roleParam = request.getParameter("roleId");
            String status = request.getParameter("status");

            Long roleId = null;

            if (roleParam != null && !roleParam.isBlank()) {
                try {
                    roleId = Long.parseLong(roleParam);
                    if (roleId <= 0) {
                        response.sendError(
                                HttpServletResponse.SC_BAD_REQUEST,
                                "Invalid role ID");
                        return;
                    }
                } catch (NumberFormatException e) {
                    response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Invalid role ID");
                    return;
                }
            }

            if (status == null) {
                status = "";
            }

            if (!status.isBlank()
                    && !status.equals("ACTIVE")
                    && !status.equals("INACTIVE")
                    && !status.equals("LOCKED")) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid status");
                return;
            }

            showUserList(request, response, search, roleId, status);
            return;
        }

        if ("create".equals(action)) {
            try {
                createUser(request, response);
            } catch (SQLException ex) {
                Logger.getLogger(UserServlet.class.getName()).log(Level.SEVERE, null, ex);
            }
            return;
        }

        response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Unsupported action");
    }

// Hiển thị danh sách và kết quả tìm kiếm
    private void showUserList(
            HttpServletRequest request,
            HttpServletResponse response,
            String search,
            Long roleId,
            String status)
            throws ServletException, IOException {

        List<User> users = userDAO.searchUsers(
                search, roleId, status);

        List<Role> roles = userDAO.findAllRoles();

        request.setAttribute("users", users);
        request.setAttribute("roles", roles);

        request.setAttribute("search", search == null ? "" : search);
        request.setAttribute("roleId", roleId);
        request.setAttribute("status", status == null ? "" : status);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/user_list.jsp")
                .forward(request, response);
    }

// Hiển thị chi tiết user
    private void showUserDetail(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        String idParam = request.getParameter("id");

        try {
            long id = Long.parseLong(idParam);

            if (id <= 0) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid user ID");
                return;
            }

            Optional<User> optionalUser = userDAO.findById(id);

            if (optionalUser.isEmpty()) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "User not found");
                return;
            }

            User user = optionalUser.get();
            request.setAttribute("user", user);

            // Nếu UserDetailDto của bạn có các trường bổ sung,
            // hãy chuyển User thành DTO tại đây.
            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/user_detail.jsp")
                    .forward(request, response);

        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid user ID");
        }
    }

// Tạo user mới
    private void createUser(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String roleParam = request.getParameter("roleId");
        String status = request.getParameter("status");

        fullName = fullName == null ? "" : fullName.trim();
        email = email == null ? "" : email.trim();

        Long roleId;

        try {
            roleId = Long.parseLong(roleParam);
            if (roleId <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException | NullPointerException e) {
            forwardCreateError(
                    request, response,
                    "Please select a valid role.");
            return;
        }

        if (fullName.isBlank()
                || email.isBlank()
                || password == null
                || password.isBlank()) {
            forwardCreateError(
                    request, response,
                    "Please fill in all required fields.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            forwardCreateError(
                    request, response,
                    "Invalid email address.");
            return;
        }

        if (userDAO.existsByEmail(email)) {
            forwardCreateError(
                    request, response,
                    "Email already exists.");
            return;
        }

        if (status == null || status.isBlank()) {
            status = "ACTIVE";
        }

        if (!status.equals("ACTIVE")
                && !status.equals("INACTIVE")
                && !status.equals("LOCKED")) {
            forwardCreateError(
                    request, response,
                    "Invalid account status.");
            return;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);
        user.setRoleId(roleId);
        user.setStatus(status);

        boolean created = userDAO.insert(user);

        if (created) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/users?created=1");
        } else {
            forwardCreateError(
                    request, response,
                    "Could not create user. Please try again.");
        }
    }

    private void forwardCreateError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("error", message);
        request.setAttribute("roles", userDAO.findAllRoles());

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/user_create.jsp")
                .forward(request, response);
    }

}
