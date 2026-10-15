package com.lms.controller;

import com.lms.dao.AdminDashboardDAO;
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
import java.sql.SQLException;
import java.util.Optional;

/**
 * Controller quản lý Account Information và cập nhật thông tin cá nhân của Admin.
 * Cho phép xem chi tiết và cập nhật: Full Name, Phone Number, Address, Avatar.
 */
@WebServlet("/admin/profile")
@MultipartConfig(
        maxFileSize = 2 * 1024 * 1024,      // 2MB
        maxRequestSize = 5 * 1024 * 1024    // 5MB
)
public class AdminProfileServlet extends HttpServlet {

    private static final String VIEW_PROFILE = "/WEB-INF/views/admin/admin_profile.jsp";

    private UserService userService;
    private AdminDashboardDAO dashboardDAO;

    @Override
    public void init() {
        userService = new UserService();
        dashboardDAO = new AdminDashboardDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        // Phục vụ ảnh đại diện (avatar) của admin
        if ("avatar".equals(action)) {
            serveAvatar(request, response);
            return;
        }

        User currentAdmin = getCurrentAdmin(request, response);
        if (currentAdmin == null) {
            return; // Đã chuyển hướng sang trang login
        }

        try {
            User adminUser = userService.getUser(String.valueOf(currentAdmin.getUserId()));
            request.setAttribute("adminUser", adminUser);
            request.setAttribute("user", adminUser);
            request.setAttribute("userDetail", adminUser);
            request.getRequestDispatcher(VIEW_PROFILE).forward(request, response);
        } catch (UserServiceException | SQLException e) {
            throw new ServletException("Không thể tải thông tin tài khoản admin", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User currentAdmin = getCurrentAdmin(request, response);
        if (currentAdmin == null) {
            return;
        }

        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");

        UserService.AvatarFile avatar = null;
        try {
            Part avatarPart = request.getPart("avatar");
            if (avatarPart != null && avatarPart.getSize() > 0) {
                byte[] bytes = avatarPart.getInputStream().readAllBytes();
                avatar = new UserService.AvatarFile(bytes, avatarPart.getContentType());
            }
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Lỗi đọc file ảnh: " + e.getMessage());
            renderCurrentProfile(request, response, currentAdmin);
            return;
        }

        UserService.AdminProfileForm form = new UserService.AdminProfileForm(fullName, phone, address);

        try {
            User updatedUser = userService.updateAdminProfile(currentAdmin.getUserId(), form, avatar);

            // Đồng bộ lại thông tin vào Session để Top Bar và các view tự động cập nhật
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.setAttribute("user", updatedUser);
                session.setAttribute(AppConstants.AUTH_USER, updatedUser);
            }

            // Ghi nhật ký hệ thống
            dashboardDAO.insertSystemLog(
                    updatedUser.getFullName(),
                    "UPDATE_PROFILE",
                    "Admin " + updatedUser.getFullName() + " đã cập nhật thông tin tài khoản cá nhân (Account Information)"
            );

            request.setAttribute("successMessage", "Cập nhật thông tin tài khoản thành công!");
            request.setAttribute("adminUser", updatedUser);
            request.setAttribute("user", updatedUser);
            request.setAttribute("userDetail", updatedUser);
            request.getRequestDispatcher(VIEW_PROFILE).forward(request, response);

        } catch (UserServiceException e) {
            request.setAttribute("errorMessage", e.getMessage());
            renderCurrentProfile(request, response, currentAdmin);
        } catch (SQLException e) {
            throw new ServletException("Lỗi cơ sở dữ liệu khi cập nhật thông tin admin", e);
        }
    }

    private void renderCurrentProfile(HttpServletRequest request, HttpServletResponse response, User currentAdmin)
            throws ServletException, IOException {
        try {
            User adminUser = userService.getUser(String.valueOf(currentAdmin.getUserId()));
            request.setAttribute("adminUser", adminUser);
            request.setAttribute("user", adminUser);
            request.setAttribute("userDetail", adminUser);
            request.getRequestDispatcher(VIEW_PROFILE).forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Không thể hiển thị trang thông tin tài khoản", e);
        }
    }

    private void serveAvatar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            User currentAdmin = getSessionUser(request);
            if (currentAdmin != null && currentAdmin.getUserId() != null) {
                idParam = String.valueOf(currentAdmin.getUserId());
            }
        }

        try {
            Optional<UserService.AvatarFile> avatar = userService.getAvatar(idParam);
            if (avatar.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setContentType(avatar.get().contentType());
            response.setContentLength(avatar.get().data().length);
            response.getOutputStream().write(avatar.get().data());
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private User getCurrentAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = getSessionUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        return user;
    }

    private User getSessionUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object authUser = session.getAttribute(AppConstants.AUTH_USER);
            if (authUser instanceof User u) {
                return u;
            }
            Object uObj = session.getAttribute("user");
            if (uObj instanceof User u) {
                return u;
            }
        }
        return null;
    }
}
