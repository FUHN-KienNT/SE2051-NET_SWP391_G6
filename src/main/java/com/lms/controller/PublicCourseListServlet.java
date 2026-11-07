package com.lms.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Keeps the former course-list URL as a redirect to student recommendations.
 */
@WebServlet(urlPatterns = {"/courses"})
public class PublicCourseListServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String destination = request.getContextPath() + "/student/home";
        String keyword = request.getParameter("keyword");
        if (keyword != null && !keyword.isBlank()) {
            destination += "?keyword=" + URLEncoder.encode(keyword.trim(), StandardCharsets.UTF_8);
        }
        response.sendRedirect(destination + "#recommended-courses");
    }
}