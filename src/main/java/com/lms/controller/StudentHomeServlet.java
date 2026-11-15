package com.lms.controller;

import com.lms.dto.StudentDashboardDTO;
import com.lms.model.User;
import com.lms.service.StudentDashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet điều khiển trang Student Home / Student Dashboard.
 * URL: /student/home
 */
@WebServlet(urlPatterns = {"/student/home", "/student/dashboard"})
public class StudentHomeServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(StudentHomeServlet.class.getName());
    private final StudentDashboardService dashboardService = new StudentDashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!authorize(request, response, "STUDENT")) {
            return;
        }
        //Chỗ này sao không dùng session mà lại lấy user trong request
        User currentUser = getCurrentUser(request);
        String studentName = currentUser.getFullName();
        StudentDashboardDTO dashboardData;
        try {
            //Get attribute of Role
            dashboardData = dashboardService.loadDashboard(currentUser.getUserId());
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load the student dashboard.", exception);
            dashboardData = StudentDashboardDTO.empty();
            request.setAttribute("dashboardError", true);
        }

        request.setAttribute("studentName", studentName);
        request.setAttribute("learningCourses", dashboardData.learningCourses());
        request.setAttribute("recommendedCourses", dashboardData.recommendedCourses());
        request.setAttribute("learningCourseCount", dashboardData.learningCourses().size());
        request.setAttribute("completedCourseCount", dashboardData.completedCourseCount());
        request.setAttribute("completedLessonCount", dashboardData.completedLessonCount());
        request.setAttribute("completedLessonsThisWeek", dashboardData.completedLessonsThisWeek());
        request.setAttribute("passedQuizCount", dashboardData.passedQuizCount());

        render(request, response, "student/home");
    }
}
