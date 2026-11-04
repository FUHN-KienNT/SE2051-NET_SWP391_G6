package com.lms.controller;

import com.lms.model.User;
import com.lms.service.CourseService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = { "/home" })
public class HomeServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(HomeServlet.class.getName());
    private final CourseService courseService = new CourseService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser != null) {
            if ("ACTIVE".equalsIgnoreCase(currentUser.getStatus())) {
                AuthRedirector.redirectByRole(request, response, currentUser);
                return;
            }

            request.getSession(false).invalidate();
        }

        String path = request.getServletPath();

        // Nút thắt: Nếu request là file tĩnh (/assets/...), chuyển tiếp cho Tomcat Default Servlet xử lý
        if (path != null && (path.startsWith("/assets/") || path.contains("."))) {
            request.getServletContext().getNamedDispatcher("default").forward(request, response);
            return;
        }

        try {
            //Binding TOP 10 courses 
            request.setAttribute("featuredCourses", courseService.getFeaturedCourses());
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load featured courses for the home page.", exception);
            request.setAttribute("featuredCourses", List.of());
            request.setAttribute("featuredCoursesError", true);
        }

        render(request, response, "home");
    }
}
