/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package com.lms.controller;

import com.lms.dao.CourseDAO;
import com.lms.dao.RegistrationDAO;
import com.lms.model.Course;
import com.lms.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** POST /courses/enroll-free – chỉ khóa price <= 0 → registration ACTIVE */
@WebServlet(urlPatterns = {"/courses/enroll-free"})
public class EnrollFreeServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(EnrollFreeServlet.class.getName());
    private final CourseDAO courseDAO = new CourseDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!authorize(request, response)) {
            return;
        }

        String idParam = request.getParameter("courseId");
        long courseId;
        try {
            courseId = Long.parseLong(idParam.trim());
        } catch (Exception e) {
            redirect(request, response, "/courses");
            return;
        }

        User user = getCurrentUser(request);
        try {
            Course course = courseDAO.findPublishedCourseById(courseId).orElse(null);
            if (course == null) {
                redirect(request, response, "/courses");
                return;
            }
            if (!course.isFree()) {
                redirect(request, response, "/courses/checkout?id=" + courseId);
                return;
            }
            if (registrationDAO.findActiveOrCompleted(user.getUserId(), courseId).isPresent()) {
                redirect(request, response, "/student/my-courses");
                return;
            }
            registrationDAO.insertActive(user.getUserId(), courseId);
            redirect(request, response, "/student/my-courses");
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Free enroll failed", e);
            redirect(request, response, "/courses/detail?id=" + courseId);
        }
    }
}