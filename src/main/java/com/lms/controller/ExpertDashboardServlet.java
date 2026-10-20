package com.lms.controller;

import com.lms.mock.MockCourseData;
import com.lms.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Servlet điều khiển trang Expert Dashboard.
 * URL: /expert/dashboard
 *
 * Hiện tại lấy dữ liệu từ MockCourseData.
 * Sau này chỉ cần thay MockCourseData bằng CourseDAO, JSP không cần sửa.
 */
@WebServlet(urlPatterns = {"/expert/dashboard"})
public class ExpertDashboardServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ── 0. Kiểm tra phân quyền truy cập Chuyên gia / Giảng viên ──
        if (!authorize(request, response, "EXPERT")) {
            return;
        }

        // ── 1. Lấy dữ liệu (Mock → sau thay bằng DAO) ──
        List<Course> courses = MockCourseData.getCourses();

        // ── 2. Tính toán thống kê ──
        int totalCourses    = courses.size();
        long pendingCourses  = MockCourseData.countByStatus(courses, "PENDING");
        long publishedCourses = MockCourseData.countByStatus(courses, "PUBLISHED");
        long rejectedCourses = MockCourseData.countByStatus(courses, "REJECTED");
        long draftCourses    = MockCourseData.countByStatus(courses, "DRAFT");
        int totalStudents   = MockCourseData.totalStudents(courses);
    
        // ── 3. Truyền dữ liệu sang JSP ──
        request.setAttribute("courses", courses);
        request.setAttribute("totalCourses", totalCourses);
        request.setAttribute("pendingCourses", pendingCourses);
        request.setAttribute("publishedCourses", publishedCourses);
        request.setAttribute("rejectedCourses", rejectedCourses);
        request.setAttribute("draftCourses", draftCourses);
        request.setAttribute("totalStudents", totalStudents);
    
        // ── 4. Forward tới JSP ──
        render(request, response, "expert/dashboard");
    }
}
