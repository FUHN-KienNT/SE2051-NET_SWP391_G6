package com.lms.service;

import com.lms.dao.StudentDashboardDAO;
import com.lms.dto.StudentDashboardDTO;
import java.sql.SQLException;

/** Business-service boundary for student dashboard data. */
public class StudentDashboardService {

    private final StudentDashboardDAO dashboardDAO;

    public StudentDashboardService() {
        this(new StudentDashboardDAO());
    }

    public StudentDashboardService(StudentDashboardDAO dashboardDAO) {
        this.dashboardDAO = dashboardDAO;
    }

    public StudentDashboardDTO loadDashboard(long studentId) throws SQLException {
        if (studentId <= 0) {
            return StudentDashboardDTO.empty();
        }
        return dashboardDAO.loadDashboard(studentId);
    }
}
