package com.lms.controller;

import com.lms.dao.CourseDAO;
import com.lms.model.Course;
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

// Public Course List - Hưng (Course Registration)
@WebServlet(urlPatterns = {"/courses"})
public class PublicCourseListServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(PublicCourseListServlet.class.getName());
    private static final int PAGE_SIZE = 6;

    private final CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = request.getParameter("keyword");
        String category = request.getParameter("category");
        String instructor = request.getParameter("instructor");
        if (keyword == null) {
            keyword = "";
        }
        if (category == null) {
            category = "";
        }
        if (instructor == null) {
            instructor = "";
        }

        int page = parsePositiveInt(request.getParameter("page"), 1);

        List<Course> pageItems = Collections.emptyList();
        List<String> categories = Collections.emptyList();
        List<String> instructors = Collections.emptyList();
        int totalItems = 0;
        int totalPages = 1;

        try {
            totalItems = courseDAO.countPublishedCourses(keyword, category, instructor);
            totalPages = Math.max(1, (int) Math.ceil(totalItems / (double) PAGE_SIZE));
            if (page > totalPages) {
                page = totalPages;
            }
            pageItems = courseDAO.findPublishedCourses(keyword, category, instructor, page, PAGE_SIZE);
            categories = courseDAO.findPublishedCategories();
            instructors = courseDAO.findPublishedInstructors();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Could not load published courses from database.", e);
            request.setAttribute("error", "Không thể tải danh sách khóa học. Vui lòng thử lại sau.");
        }

        int fromIndex = (page - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + pageItems.size(), totalItems);
        int fromDisplay = totalItems == 0 ? 0 : fromIndex + 1;
        int toDisplay = totalItems == 0 ? 0 : fromIndex + pageItems.size();

        request.setAttribute("courses", pageItems);
        request.setAttribute("categories", categories);
        request.setAttribute("instructors", instructors);
        request.setAttribute("keyword", keyword);
        request.setAttribute("category", category);
        request.setAttribute("instructor", instructor);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("fromItem", fromDisplay);
        request.setAttribute("toItem", toDisplay);

        render(request, response, "course/public_list");
    }

    private static int parsePositiveInt(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            return value > 0 ? value : fallback;
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }
}