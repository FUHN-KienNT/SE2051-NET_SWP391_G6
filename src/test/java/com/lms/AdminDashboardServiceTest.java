package com.lms;

import com.lms.dao.AdminDashboardDAO;
import com.lms.service.AdminDashboardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdminDashboardServiceTest {

    private final AdminDashboardService dashboardService = new AdminDashboardService();
    private final AdminDashboardDAO dashboardDAO = new AdminDashboardDAO();

    @Test
    @DisplayName("AdminDashboardService: Overview should load all metrics and tables successfully")
    void testGetDashboardOverview() throws SQLException {
        AdminDashboardService.DashboardOverview overview = dashboardService.getDashboardOverview("desc");
        assertNotNull(overview);

        // User metrics
        assertNotNull(overview.userMetrics());
        assertTrue(overview.userMetrics().totalUsers() > 0, "Total users should be greater than 0");
        assertTrue(overview.userMetrics().adminCount() > 0, "Admin count should be greater than 0");

        // Course metrics
        assertNotNull(overview.courseMetrics());
        assertTrue(overview.courseMetrics().totalCourses() >= 0);

        // Enrolled courses
        assertNotNull(overview.mostEnrolledCourses());

        // Revenue items
        assertNotNull(overview.revenueItems());
        assertNotNull(overview.formattedTotalRevenue());

        // Activity logs
        assertNotNull(overview.activityLogs());
        assertFalse(overview.activityLogs().isEmpty(), "Activity logs should contain initial logs");

        // Sort order
        assertEquals("desc", overview.sortOrder());
    }

    @Test
    @DisplayName("AdminDashboardService: Sort ascending should work")
    void testGetDashboardOverviewAscending() throws SQLException {
        AdminDashboardService.DashboardOverview overview = dashboardService.getDashboardOverview("asc");
        assertNotNull(overview);
        assertEquals("asc", overview.sortOrder());
        assertNotNull(overview.mostEnrolledCourses());
    }

    @Test
    @DisplayName("AdminDashboardDAO: Insert and retrieve system activity log")
    void testInsertAndRetrieveLog() throws SQLException {
        String testAction = "TEST_ACTION";
        String testDesc = "Admin UnitTest đã thực hiện kiểm thử";
        dashboardDAO.insertSystemLog("TestAdmin", testAction, testDesc);

        List<AdminDashboardDAO.ActivityLog> logs = dashboardDAO.getRecentActivityLogs(5);
        assertNotNull(logs);
        assertFalse(logs.isEmpty());

        boolean found = logs.stream().anyMatch(l -> testAction.equals(l.actionType()) && testDesc.equals(l.description()));
        assertTrue(found, "Newly inserted log should be found in recent activity logs");
    }

    @Test
    @DisplayName("AdminDashboardDAO: Locked accounts query")
    void testLockedAccountsQuery() throws SQLException {
        AdminDashboardDAO.UserMetrics metrics = dashboardDAO.getUserMetrics();
        assertNotNull(metrics.lockedUsers());
        assertEquals(metrics.lockedCount(), metrics.lockedUsers().size());
    }
}
