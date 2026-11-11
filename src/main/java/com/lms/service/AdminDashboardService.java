package com.lms.service;

import com.lms.dao.AdminDashboardDAO;

import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;

/**
 * Service xử lý nghiệp vụ cho Admin Dashboard.
 */
public class AdminDashboardService {

    private final AdminDashboardDAO dashboardDAO;

    public AdminDashboardService() {
        this(new AdminDashboardDAO());
    }

    public AdminDashboardService(AdminDashboardDAO dashboardDAO) {
        this.dashboardDAO = dashboardDAO;
    }

    public record DashboardOverview(
            AdminDashboardDAO.UserMetrics userMetrics,
            AdminDashboardDAO.CourseMetrics courseMetrics,
            List<AdminDashboardDAO.EnrolledCourse> mostEnrolledCourses,
            String formattedTotalRevenue,
            int totalRegistrations
    ) {
        public AdminDashboardDAO.UserMetrics getUserMetrics() { return userMetrics; }
        public AdminDashboardDAO.CourseMetrics getCourseMetrics() { return courseMetrics; }
        public List<AdminDashboardDAO.EnrolledCourse> getMostEnrolledCourses() { return mostEnrolledCourses; }
        public String getFormattedTotalRevenue() { return formattedTotalRevenue; }
        public int getTotalRegistrations() { return totalRegistrations; }
    }

    /**
     * Tải dữ liệu tổng quan cho trang Dashboard.
     */
    public DashboardOverview getDashboardOverview() throws SQLException {
        AdminDashboardDAO.UserMetrics userMetrics = dashboardDAO.getUserMetrics();
        AdminDashboardDAO.CourseMetrics courseMetrics = dashboardDAO.getCourseMetrics();
        List<AdminDashboardDAO.EnrolledCourse> enrolledCourses = dashboardDAO.getMostEnrolledCourses(false, 3);
        AdminDashboardDAO.RevenueSummary revenueSummary = dashboardDAO.getRevenueSummary();

        DecimalFormat df = new DecimalFormat("#,###");
        String formattedTotalRevenue = df.format(revenueSummary.totalRevenue()).replace(',', '.') + " ₫";

        return new DashboardOverview(
                userMetrics,
                courseMetrics,
                enrolledCourses,
                formattedTotalRevenue,
                revenueSummary.totalRegistrations()
        );
    }
}

