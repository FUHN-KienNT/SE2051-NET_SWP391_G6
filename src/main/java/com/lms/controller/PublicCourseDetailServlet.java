package com.lms.controller;

import com.lms.model.Course;
import com.lms.service.CourseService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Public Course Detail - Hưng (Course Registration).
 * Controller mỏng: parse id → CourseService → set attribute → JSP.
 */
@WebServlet(urlPatterns = {"/courses/detail"})
public class PublicCourseDetailServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(PublicCourseDetailServlet.class.getName());

    private CourseService courseService;

    @Override
    public void init() {
        courseService = new CourseService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            redirect(request, response, "/courses");
            return;
        }

        long courseId;
        try {
            courseId = Long.parseLong(idParam.trim());
        } catch (NumberFormatException e) {
            redirect(request, response, "/courses");
            return;
        }

        try {
            Course course = courseService.findPublishedCourseById(courseId).orElse(null);
            if (course == null) {
                request.setAttribute("error", "Không tìm thấy khóa học.");
                request.setAttribute("course", null);
            } else {
                request.setAttribute("course", course);
                request.setAttribute("error", null);

                // Kiểm tra xem học viên hiện tại đã đăng ký khóa học này chưa
                com.lms.model.User currentUser = getCurrentUser(request);
                boolean isAlreadyRegistered = false;
                if (currentUser != null) {
                    isAlreadyRegistered = courseService.isAlreadyRegistered(currentUser.getUserId(), courseId);
                }
                request.setAttribute("isAlreadyRegistered", isAlreadyRegistered);
            }
        } catch (SQLException exception) {
            LOGGER.log(Level.WARNING, "Could not load the published course from the database.", exception);
            request.setAttribute("error", "Không thể tải thông tin khóa học. Vui lòng thử lại sau.");
            request.setAttribute("course", null);
        }

        render(request, response, "course/public_detail");
    }
}