package com.lms.service;

import com.lms.dao.AdminDashboardDAO;
import com.lms.model.User;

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
            String sortOrder,
            List<AdminDashboardDAO.CourseRevenue> revenueItems,
            double totalRevenue,
            String formattedTotalRevenue,
            int totalRegistrations,
            List<AdminDashboardDAO.ActivityLog> activityLogs,
            List<User> lockedUsers
    ) {
        public AdminDashboardDAO.UserMetrics getUserMetrics() { return userMetrics; }
        public AdminDashboardDAO.CourseMetrics getCourseMetrics() { return courseMetrics; }
        public List<AdminDashboardDAO.EnrolledCourse> getMostEnrolledCourses() { return mostEnrolledCourses; }
        public String getSortOrder() { return sortOrder; }
        public List<AdminDashboardDAO.CourseRevenue> getRevenueItems() { return revenueItems; }
        public double getTotalRevenue() { return totalRevenue; }
        public String getFormattedTotalRevenue() { return formattedTotalRevenue; }
        public int getTotalRegistrations() { return totalRegistrations; }
        public List<AdminDashboardDAO.ActivityLog> getActivityLogs() { return activityLogs; }
        public List<User> getLockedUsers() { return lockedUsers; }
    }

    /**
     * Tải toàn bộ dữ liệu tổng quan cho trang Dashboard.
     * @param sortParam "asc" hoặc "desc" (mặc định "desc")
     */
    public DashboardOverview getDashboardOverview(String sortParam) throws SQLException {
        boolean ascending = "asc".equalsIgnoreCase(sortParam);
        String currentSort = ascending ? "asc" : "desc";

        AdminDashboardDAO.UserMetrics userMetrics = dashboardDAO.getUserMetrics();
        AdminDashboardDAO.CourseMetrics courseMetrics = dashboardDAO.getCourseMetrics();
        List<AdminDashboardDAO.EnrolledCourse> enrolledCourses = dashboardDAO.getMostEnrolledCourses(ascending, 3);
        List<AdminDashboardDAO.CourseRevenue> revenueList = dashboardDAO.getCourseRevenueList();
        List<AdminDashboardDAO.ActivityLog> activityLogs = dashboardDAO.getRecentActivityLogs(30);
        List<User> lockedUsers = userMetrics.lockedUsers();

        double totalRevenue = 0;
        int totalRegistrations = 0;
        for (AdminDashboardDAO.CourseRevenue r : revenueList) {
            totalRevenue += r.totalRevenue();
            totalRegistrations += r.registrationCount();
        }

        DecimalFormat df = new DecimalFormat("#,###");
        String formattedTotalRevenue = df.format(totalRevenue).replace(',', '.') + " ₫";

        return new DashboardOverview(
                userMetrics,
                courseMetrics,
                enrolledCourses,
                currentSort,
                revenueList,
                totalRevenue,
                formattedTotalRevenue,
                totalRegistrations,
                activityLogs,
                lockedUsers
        );
    }

    /**
     * Mở khóa tài khoản người dùng và ghi nhật ký hệ thống.
     */
    public boolean unlockUser(Long userId, String adminName) throws SQLException {
        if (userId == null || userId <= 0) {
            return false;
        }

        boolean success = dashboardDAO.unlockUser(userId);
        if (success) {
            String admin = (adminName == null || adminName.isBlank()) ? "Administrator" : adminName;
            dashboardDAO.insertSystemLog(
                    admin,
                    "UNLOCK_USER",
                    "Admin " + admin + " đã mở khóa (Unlock) tài khoản User ID #" + userId + " về trạng thái ACTIVE"
            );
        }
        return success;
    }

    /**
     * Ghi nhật ký quản trị.
     */
    public void recordLog(String adminName, String actionType, String description) {
        dashboardDAO.insertSystemLog(adminName, actionType, description);
    }
}
