/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package com.lms.controller;

import com.lms.dao.CourseDAO;
import com.lms.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

// Public Course Detail - Hưng (Course Registration)
@WebServlet(urlPatterns = {"/courses/detail"})
public class PublicCourseDetailServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(PublicCourseDetailServlet.class.getName());
    private final CourseDAO courseDAO = new CourseDAO();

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

        Course course = null;
        try {
            course = courseDAO.findPublishedCourseById(courseId).orElse(null);
        } catch (SQLException exception) {
            LOGGER.log(Level.WARNING, "Could not load the published course from the database.", exception);
            request.setAttribute("error", "Không thể tải thông tin khóa học. Vui lòng thử lại sau.");
            request.setAttribute("course", null);
            render(request, response, "course/public_detail");
            return;
        }

        if (course == null) {
            request.setAttribute("error", "Không tìm thấy khóa học.");
            request.setAttribute("course", null);
        } else {
            request.setAttribute("course", course);
            request.setAttribute("error", null);
        }

        render(request, response, "course/public_detail");
    }
}