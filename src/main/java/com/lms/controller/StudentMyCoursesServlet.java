package com.lms.controller;

import com.lms.dto.StudentCourseDTO;
import com.lms.mock.MockStudentCourseData;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Servlet điều khiển màn hình "Khóa học của tôi" (Student My Courses).
 * URL: /student/my-courses
 *
 * Luồng: Servlet → MockStudentCourseData → request attributes → JSP.
 * Sau này thay MockStudentCourseData bằng DAO thực tế.
 */
@WebServlet(urlPatterns = {"/student/my-courses", "/my-courses"})
public class StudentMyCoursesServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/student/home#learning-courses");
    }
}
