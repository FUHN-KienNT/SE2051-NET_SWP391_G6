package com.lms.controller;

import com.lms.service.CourseService;
import com.lms.service.CourseService.PublishedCoursePage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Public Course List - Hưng (Course Registration).
 * Controller mỏng: parse request → CourseService → set attribute → JSP.
 */
@WebServlet(urlPatterns = {"/courses"})
public class PublicCourseListServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(PublicCourseListServlet.class.getName());

    private CourseService courseService;

    @Override
    public void init() {
        courseService = new CourseService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = request.getParameter("keyword");
        String category = request.getParameter("category");
        String instructor = request.getParameter("instructor");
        int page = parsePositiveInt(request.getParameter("page"), 1);

        try {
            PublishedCoursePage result = courseService.getPublishedCoursePage(
                    keyword, category, instructor, page);

            request.setAttribute("courses", result.courses());
            request.setAttribute("categories", result.categories());
            request.setAttribute("instructors", result.instructors());
            request.setAttribute("keyword", keyword == null ? "" : keyword);
            request.setAttribute("category", category == null ? "" : category);
            request.setAttribute("instructor", instructor == null ? "" : instructor);
            request.setAttribute("currentPage", result.currentPage());
            request.setAttribute("totalPages", result.totalPages());
            request.setAttribute("totalItems", result.totalItems());
            request.setAttribute("fromItem", result.fromItem());
            request.setAttribute("toItem", result.toItem());
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Could not load published courses from database.", e);
            request.setAttribute("error", "Không thể tải danh sách khóa học. Vui lòng thử lại sau.");
            request.setAttribute("courses", java.util.Collections.emptyList());
            request.setAttribute("categories", java.util.Collections.emptyList());
            request.setAttribute("instructors", java.util.Collections.emptyList());
            request.setAttribute("keyword", keyword == null ? "" : keyword);
            request.setAttribute("category", category == null ? "" : category);
            request.setAttribute("instructor", instructor == null ? "" : instructor);
            request.setAttribute("currentPage", 1);
            request.setAttribute("totalPages", 1);
            request.setAttribute("totalItems", 0);
            request.setAttribute("fromItem", 0);
            request.setAttribute("toItem", 0);
        }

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