package com.lms.controller;

import com.lms.dao.ManagerDashboardDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Controller cho Manager Dashboard:
 * - Metrics: Tổng khóa học, Khóa học chờ duyệt, Tổng số lượng học sinh đăng ký khóa
 * - Top 5 khóa học nhiều người đăng ký nhất (Tên course, Expert phụ trách, Số lượt đăng ký, State)
 */
@WebServlet(urlPatterns = {"/manager/dashboard"})
public class ManagerDashboardServlet extends BaseServlet {

    private ManagerDashboardDAO dashboardDAO;

    @Override
    public void init() {
        dashboardDAO = new ManagerDashboardDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        ManagerDashboardDAO.ManagerMetrics metrics = dashboardDAO.getMetrics();
        List<ManagerDashboardDAO.TopCourse> topCourses = dashboardDAO.getTop5Courses();

        request.setAttribute("metrics", metrics);
        request.setAttribute("topCourses", topCourses);

        render(request, response, "manager/dashboard");
    }
}
