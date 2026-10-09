package com.lms.controller;

import com.lms.dto.LessonViewDTO;
import com.lms.mock.MockLessonData;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Servlet điều khiển màn hình học bài (Lesson View - Student).
 * URL: /student/lesson, /lesson
 * <p>
 * Luồng: Student → LessonViewServlet → MockLessonData → request attributes → lesson-view.jsp
 */
@WebServlet(urlPatterns = {"/student/lesson", "/lesson"})
public class LessonViewServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        /* ── Đọc tham số ── */
        Long courseId = parseLong(request.getParameter("courseId"), 1L);
        Long lessonId = parseLong(request.getParameter("lessonId"), null);

        /* ── Lấy dữ liệu bài học ── */
        LessonViewDTO lessonView = MockLessonData.getLessonView(courseId, lessonId);

        /* ── Đưa vào request ── */
        request.setAttribute("lessonView", lessonView);
        request.setAttribute("course", lessonView);
        request.setAttribute("currentLesson", lessonView.getCurrentLesson());
        request.setAttribute("prevLesson", lessonView.getPrevLesson());
        request.setAttribute("nextLesson", lessonView.getNextLesson());
        request.setAttribute("modules", lessonView.getModules());
        request.setAttribute("studentName", "Tris Student");

        render(request, response, "student/lesson-view");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        Long courseId = parseLong(request.getParameter("courseId"), 1L);
        Long lessonId = parseLong(request.getParameter("lessonId"), null);

        if ("toggleComplete".equalsIgnoreCase(action) || "markComplete".equalsIgnoreCase(action)) {
            if (lessonId != null) {
                boolean completed = MockLessonData.toggleLessonComplete(courseId, lessonId);
                LessonViewDTO updatedView = MockLessonData.getLessonView(courseId, lessonId);

                // Nếu là AJAX request, trả về JSON
                String requestedWith = request.getHeader("X-Requested-With");
                if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(String.format(
                            "{\"success\": true, \"completed\": %b, \"progressPercent\": %d, \"completedLessons\": %d, \"totalLessons\": %d, \"remainingLessons\": %d}",
                            completed,
                            updatedView.getProgressPercent(),
                            updatedView.getCompletedLessons(),
                            updatedView.getTotalLessons(),
                            updatedView.getRemainingLessons()
                    ));
                    return;
                }
            }
        }

        // Redirect lại trang bài học
        String redirectUrl = request.getContextPath() + "/student/lesson?courseId=" + courseId;
        if (lessonId != null) {
            redirectUrl += "&lessonId=" + lessonId;
        }
        response.sendRedirect(redirectUrl);
    }

    private Long parseLong(String val, Long defaultVal) {
        if (val == null || val.trim().isEmpty()) {
            return defaultVal;
        }
        try {
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }
}
