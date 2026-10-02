package com.lms.controller;

import com.lms.mock.MockCourseData;
import com.lms.model.Course;
import com.lms.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Servlet điều khiển trang Student Home / Student Dashboard.
 * URL: /student/home
 */
@WebServlet(urlPatterns = {"/student/home", "/student/dashboard"})
public class StudentHomeServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy thông tin user hiện tại nếu có
        User currentUser = getCurrentUser(request);
        String studentName = "Tris Student";
        if (currentUser != null && currentUser.getFullName() != null && !currentUser.getFullName().trim().isEmpty()) {
            studentName = currentUser.getFullName();
        }

        // Lấy danh sách khóa học từ MockCourseData
        List<Course> learningCourses = MockCourseData.getLearningCourses();
        List<Course> recommendedCourses = MockCourseData.getRecommendedCourses();

        // Truyền dữ liệu thống kê & danh sách sang JSP
        request.setAttribute("studentName", studentName);
        request.setAttribute("learningCourses", learningCourses);
        request.setAttribute("recommendedCourses", recommendedCourses);
        request.setAttribute("learningCourseCount", 3);
        request.setAttribute("completedCourseCount", 5);
        request.setAttribute("completedLessonCount", 24);
        request.setAttribute("certificateCount", 3);

        // Forward tới JSP
        render(request, response, "student/home");
    }
}
