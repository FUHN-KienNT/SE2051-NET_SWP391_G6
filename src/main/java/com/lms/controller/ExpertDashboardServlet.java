package com.lms.controller;

import com.lms.dao.ExpertCourseDAO;
import com.lms.dao.ExpertCourseDAO.DashboardStats;
import com.lms.model.Category;
import com.lms.model.Course;
import com.lms.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet điều khiển trang Expert Dashboard.
 * URL: /expert/dashboard
 */
@WebServlet(urlPatterns = {"/expert/dashboard"})
public class ExpertDashboardServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(ExpertDashboardServlet.class.getName());
    private static final int PAGE_SIZE = 3;
    private final ExpertCourseDAO courseDAO = new ExpertCourseDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!authorize(request, response, "EXPERT")) {
            return;
        }

        User expert = getCurrentUser(request);
        String keyword = trim(request.getParameter("keyword"));
        Long categoryId = parsePositiveLong(request.getParameter("categoryId"));
        int page = parsePage(request.getParameter("page"));

        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedCategoryId", categoryId);

        try {
            DashboardStats stats = courseDAO.loadStats(expert.getUserId());
            List<Category> categories = courseDAO.findCategories(expert.getUserId());
            int totalItems = courseDAO.countCourses(expert.getUserId(), keyword, categoryId);
            int totalPages = Math.max(1, (int) Math.ceil(totalItems / (double) PAGE_SIZE));
            page = Math.min(page, totalPages);
            List<Course> courses = totalItems == 0
                    ? Collections.emptyList()
                    : courseDAO.findCourses(expert.getUserId(), keyword, categoryId,
                            (page - 1) * PAGE_SIZE, PAGE_SIZE);

            request.setAttribute("courses", courses);
            request.setAttribute("categories", categories);
            request.setAttribute("totalCourses", stats.totalCourses());
            request.setAttribute("totalLessons", stats.totalLessons());
            request.setAttribute("totalStudents", stats.totalStudents());
            request.setAttribute("totalItems", totalItems);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load the expert dashboard.", exception);
            request.setAttribute("dashboardError", true);
            request.setAttribute("courses", Collections.emptyList());
            request.setAttribute("categories", Collections.emptyList());
            request.setAttribute("totalCourses", 0);
            request.setAttribute("totalLessons", 0);
            request.setAttribute("totalStudents", 0);
            request.setAttribute("totalItems", 0);
            request.setAttribute("currentPage", 1);
            request.setAttribute("totalPages", 1);
        }

        render(request, response, "expert/dashboard");
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private Long parsePositiveLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            long parsed = Long.parseLong(value.trim());
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private int parsePage(String value) {
        if (value == null || value.isBlank()) {
            return 1;
        }
        try {
            return Math.max(1, Integer.parseInt(value.trim()));
        } catch (NumberFormatException exception) {
            return 1;
        }
    }
}
