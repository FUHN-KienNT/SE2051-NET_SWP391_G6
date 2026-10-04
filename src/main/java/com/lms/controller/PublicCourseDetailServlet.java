/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package com.lms.controller;

import com.lms.mock.MockCourseData;
import com.lms.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

// Public Course Detail - Hưng (Course Registration)
@WebServlet(urlPatterns = {"/courses/detail"})
public class PublicCourseDetailServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            redirect(request, response, "/courses");
            return;
        }

        Long courseId;
        try {
            courseId = Long.parseLong(idParam.trim());
        } catch (NumberFormatException e) {
            redirect(request, response, "/courses");
            return;
        }

        // Load course PUBLISHED by id (mock) – Hưng
        Course course = MockCourseData.getPublishedCourseById(courseId);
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