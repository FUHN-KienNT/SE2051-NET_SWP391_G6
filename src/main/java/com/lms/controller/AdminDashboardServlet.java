package com.lms.controller;

import com.lms.model.User;
import com.lms.service.AdminDashboardService;
import com.lms.util.AppConstants;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Controller cho Admin Dashboard.
 * Xử lý nạp dữ liệu thống kê, sắp xếp khóa học và mở khóa tài khoản.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private static final String VIEW_DASHBOARD = "/WEB-INF/views/admin/dashboard.jsp";

    private AdminDashboardService dashboardService;

    @Override
    public void init() {
        dashboardService = new AdminDashboardService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        loadDashboard(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if ("unlock".equalsIgnoreCase(action)) {
            handleUnlockUser(request, response);
            return;
        }

        loadDashboard(request, response);
    }

    private void loadDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String sortParam = request.getParameter("sort");
        if (sortParam == null || sortParam.isBlank()) {
            sortParam = request.getParameter("sortOrder");
        }

        try {
            AdminDashboardService.DashboardOverview overview = dashboardService.getDashboardOverview(sortParam);

            request.setAttribute("overview", overview);
            request.setAttribute("userMetrics", overview.userMetrics());
            request.setAttribute("courseMetrics", overview.courseMetrics());
            request.setAttribute("mostEnrolledCourses", overview.mostEnrolledCourses());
            request.setAttribute("sortOrder", overview.sortOrder());
            request.setAttribute("revenueItems", overview.revenueItems());
            request.setAttribute("totalRevenue", overview.totalRevenue());
            request.setAttribute("formattedTotalRevenue", overview.formattedTotalRevenue());
            request.setAttribute("totalRegistrations", overview.totalRegistrations());
            request.setAttribute("activityLogs", overview.activityLogs());
            request.setAttribute("lockedUsers", overview.lockedUsers());

            // Tương thích ngược với các biến đơn giản
            request.setAttribute("totalUsers", overview.userMetrics().totalUsers());
            request.setAttribute("totalCourses", overview.courseMetrics().totalCourses());
            request.setAttribute("activeCourses", overview.courseMetrics().activeCourses());
            request.setAttribute("lockedCount", overview.userMetrics().lockedCount());

            request.getRequestDispatcher(VIEW_DASHBOARD).forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Database error loading admin dashboard", e);
        }
    }

    private void handleUnlockUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String userIdStr = request.getParameter("userId");
        Long userId = null;
        if (userIdStr != null && !userIdStr.isBlank()) {
            try {
                userId = Long.valueOf(userIdStr.trim());
            } catch (NumberFormatException ignored) {}
        }

        if (userId == null) {
            request.setAttribute("errorMessage", "Mã tài khoản không hợp lệ.");
            loadDashboard(request, response);
            return;
        }

        try {
            boolean unlocked = dashboardService.unlockUser(userId, currentAdminName(request));
            if (unlocked) {
                request.setAttribute("successMessage", "Đã mở khóa (Unlock) tài khoản #" + userId + " thành công.");
            } else {
                request.setAttribute("errorMessage", "Không thể mở khóa tài khoản #" + userId + ".");
            }
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Lỗi cơ sở dữ liệu khi mở khóa tài khoản: " + e.getMessage());
        }

        loadDashboard(request, response);
    }

    // lấy tên quản trị viên
    private String currentAdminName(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object authUser = session.getAttribute(AppConstants.AUTH_USER);
            if (authUser instanceof User u && u.getFullName() != null && !u.getFullName().isBlank()) {
                return u.getFullName();
            }
            Object userObj = session.getAttribute("user");
            if (userObj instanceof User u && u.getFullName() != null && !u.getFullName().isBlank()) {
                return u.getFullName();
            }
        }
        return "Administrator";
    }
}