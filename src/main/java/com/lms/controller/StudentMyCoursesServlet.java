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

        /* ── Lấy danh sách khóa học ── */
        List<StudentCourseDTO> allCourses = MockStudentCourseData.getMyCourses();

        /* ── Tính thống kê ── */
        int totalCourses = allCourses.size();
        long inProgressCount = allCourses.stream()
                .filter(c -> "Đang học".equals(c.getStatus())).count();
        long notStartedCount = allCourses.stream()
                .filter(c -> "Chưa bắt đầu".equals(c.getStatus())).count();
        long completedCount = allCourses.stream()
                .filter(c -> "Đã hoàn thành".equals(c.getStatus())).count();

        /* ── Đưa vào request ── */
        request.setAttribute("myCourses", allCourses);
        request.setAttribute("totalCourses", totalCourses);
        request.setAttribute("inProgressCount", inProgressCount);
        request.setAttribute("notStartedCount", notStartedCount);
        request.setAttribute("completedCount", completedCount);
        request.setAttribute("studentName", "Tris Student");

        render(request, response, "student/my-courses");
    }
}
