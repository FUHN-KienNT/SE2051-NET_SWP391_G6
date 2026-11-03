package com.lms.controller;

import java.io.IOException;

import com.lms.dao.StudentLessonDAO;
import com.lms.dto.LessonViewDTO;
import com.lms.mock.MockLessonData;
import com.lms.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet điều khiển màn hình học bài (Lesson View - Student). URL:
 * /student/lesson, /lesson
 * <p>
 * Luồng: Student → LessonViewServlet → MockLessonData → request attributes →
 * lesson-view.jsp
 */
@WebServlet(urlPatterns = {"/student/lesson", "/lesson"})
public class LessonViewServlet extends BaseServlet {

    private final StudentLessonDAO studentLessonDAO = new StudentLessonDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        /* ── Đọc tham số ── */
        Long courseId = parseLong(request.getParameter("courseId"), 1L);
        Long lessonId = parseLong(request.getParameter("lessonId"), null);

        User currentUser = getCurrentUser(request);
        LessonViewDTO lessonView;
        boolean expertPreview = currentUser != null && "EXPERT".equalsIgnoreCase(currentUser.getRole());
        if (expertPreview) {
            try {
                if (currentUser.getUserId() == null
                        || !studentLessonDAO.isCourseOwnedByExpert(courseId, currentUser.getUserId())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                lessonView = studentLessonDAO.loadCourse(courseId, lessonId, currentUser.getUserId())
                        .orElse(null);
                if (lessonView == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Khóa học chưa có bài học.");
                    return;
                }
            } catch (java.sql.SQLException exception) {
                throw new ServletException("Could not load expert lesson content from the database.", exception);
            }
        } else if (currentUser == null) {
            lessonView = MockLessonData.getLessonView(courseId, lessonId);
        } else {
            try {
                lessonView = studentLessonDAO.loadCourse(courseId, lessonId, currentUser.getUserId())
                        .orElseGet(() -> MockLessonData.getLessonView(courseId, lessonId));
            } catch (java.sql.SQLException exception) {
                throw new ServletException("Could not load lesson content from the database.", exception);
            }
        }

        /* ── Đưa vào request ── */
        request.setAttribute("lessonView", lessonView);
        request.setAttribute("course", lessonView);
        request.setAttribute("currentLesson", lessonView.getCurrentLesson());
        request.setAttribute("prevLesson", lessonView.getPrevLesson());
        request.setAttribute("nextLesson", lessonView.getNextLesson());
        request.setAttribute("modules", lessonView.getModules());
        request.setAttribute("studentName", currentUser == null ? "Tris Student" : currentUser.getFullName());
        request.setAttribute("expertPreview", expertPreview);

        render(request, response, "student/lesson-view");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        Long courseId = parseLong(request.getParameter("courseId"), 1L);
        Long lessonId = parseLong(request.getParameter("lessonId"), null);

        User currentUser = getCurrentUser(request);
        if (currentUser != null && "EXPERT".equalsIgnoreCase(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Chế độ xem bài học của chuyên gia chỉ cho phép đọc.");
            return;
        }

        if ("toggleComplete".equalsIgnoreCase(action) || "markComplete".equalsIgnoreCase(action)) {
            if (lessonId != null) {
                boolean completed;
                LessonViewDTO updatedView;
                try {
                    var databaseView = currentUser == null ? java.util.Optional.<LessonViewDTO>empty()
                            : studentLessonDAO.loadCourse(courseId, lessonId, currentUser.getUserId());
                    if (databaseView.isPresent()) {
                        completed = studentLessonDAO.toggleComplete(currentUser.getUserId(), lessonId);
                        updatedView = studentLessonDAO.loadCourse(courseId, lessonId, currentUser.getUserId())
                                .orElse(databaseView.get());
                    } else {
                        completed = MockLessonData.toggleLessonComplete(courseId, lessonId);
                        updatedView = MockLessonData.getLessonView(courseId, lessonId);
                    }
                } catch (java.sql.SQLException exception) {
                    throw new ServletException("Could not update lesson progress.", exception);
                }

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
