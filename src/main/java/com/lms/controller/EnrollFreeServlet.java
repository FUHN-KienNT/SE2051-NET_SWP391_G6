/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package com.lms.controller;

import com.lms.model.Course;
import com.lms.model.User;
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
 * POST /courses/enroll-free – chỉ khóa price &lt;= 0 → registration ACTIVE.
 * Controller mỏng → CourseService.
 */
@WebServlet(urlPatterns = {"/courses/enroll-free"})
public class EnrollFreeServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(EnrollFreeServlet.class.getName());

    private CourseService courseService;

    @Override
    public void init() {
        courseService = new CourseService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!authorize(request, response)) {
            return;
        }

        Long courseId = parseId(request.getParameter("courseId"));
        if (courseId == null) {
            redirect(request, response, "/courses");
            return;
        }

        User user = getCurrentUser(request);
        try {
            Course course = courseService.findPublishedCourseById(courseId).orElse(null);
            if (course == null) {
                redirect(request, response, "/courses");
                return;
            }
            if (!course.isFree()) {
                redirect(request, response, "/courses/checkout?id=" + courseId);
                return;
            }
            if (courseService.isAlreadyRegistered(user.getUserId(), courseId)) {
                redirect(request, response, "/student/lesson?courseId=" + courseId);
                return;
            }

            boolean ok = courseService.enrollFree(user.getUserId(), courseId);
            if (ok) {
                redirect(request, response, "/student/lesson?courseId=" + courseId);
            } else {
                redirect(request, response, "/courses/detail?id=" + courseId);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Free enroll failed", e);
            redirect(request, response, "/courses/detail?id=" + courseId);
        }
    }

    private static Long parseId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            long v = Long.parseLong(raw.trim());
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}