package com.lms.controller;

import com.lms.service.AdminDashboardService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Controller cho Admin Dashboard.
 * Xử lý nạp dữ liệu thống kê tổng quan hệ thống.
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
        doGet(request, response);
    }

    private void loadDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            AdminDashboardService.DashboardOverview overview = dashboardService.getDashboardOverview();

            request.setAttribute("userMetrics", overview.userMetrics());
            request.setAttribute("courseMetrics", overview.courseMetrics());
            request.setAttribute("mostEnrolledCourses", overview.mostEnrolledCourses());
            request.setAttribute("formattedTotalRevenue", overview.formattedTotalRevenue());
            request.setAttribute("totalRegistrations", overview.totalRegistrations());

            request.getRequestDispatcher(VIEW_DASHBOARD).forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Database error loading admin dashboard", e);
        }
    }
}
