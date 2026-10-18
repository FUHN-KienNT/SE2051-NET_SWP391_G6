/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package com.lms.controller;

import com.lms.model.User;
import com.lms.service.CourseService;
import com.lms.service.CourseService.RegistrationHistoryPage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Registration History – Hưng (Course Registration).
 * Student xem lịch sử đăng ký khóa học của mình (DB thật).
 * URL: /student/registration-history
 */
@WebServlet(urlPatterns = {"/student/registration-history", "/student/registrations"})
public class RegistrationHistoryServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(RegistrationHistoryServlet.class.getName());

    private CourseService courseService;

    @Override
    public void init() {
        courseService = new CourseService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!authorize(request, response)) {
            return;
        }

        User user = getCurrentUser(request);
        try {
            RegistrationHistoryPage page = courseService.getRegistrationHistory(user.getUserId());

            request.setAttribute("registrations", page.items());
            request.setAttribute("total", page.total());
            request.setAttribute("pendingCount", page.pendingCount());
            request.setAttribute("activeCount", page.activeCount());
            request.setAttribute("completedCount", page.completedCount());
            request.setAttribute("cancelledCount", page.cancelledCount());
            request.setAttribute("error", null);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Could not load registration history", e);
            request.setAttribute("registrations", Collections.emptyList());
            request.setAttribute("total", 0);
            request.setAttribute("pendingCount", 0L);
            request.setAttribute("activeCount", 0L);
            request.setAttribute("completedCount", 0L);
            request.setAttribute("cancelledCount", 0L);
            request.setAttribute("error", "Không thể tải lịch sử đăng ký. Vui lòng thử lại sau.");
        }

        render(request, response, "student/registration_history");
    }
}