package com.lms.controller;

import com.lms.dao.ExpertLessonDAO;
import com.lms.dao.ExpertLessonDAO.Statistics;
import com.lms.dto.ExpertLessonDTO;
import com.lms.model.Course;
import com.lms.model.CourseModule;
import com.lms.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = {"/expert/lessons"})
public class ExpertLessonManagementServlet extends BaseServlet {

    private static final Logger LOGGER =
            Logger.getLogger(ExpertLessonManagementServlet.class.getName());
    private static final int PAGE_SIZE = 8;
    private final ExpertLessonDAO lessonDAO = new ExpertLessonDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!authorize(request, response, "EXPERT")) {
            return;
        }

        User expert = getCurrentUser(request);
        if ("1".equals(request.getParameter("created"))) {
            request.setAttribute("createSuccess", "Tạo bài học thành công.");
        }
        if ("1".equals(request.getParameter("deleted"))) {
            request.setAttribute("deleteSuccess", "Xóa bài học thành công.");
        }
        try {
            Statistics statistics = lessonDAO.loadStatistics(expert.getUserId());
            List<Course> courses = lessonDAO.findCourses(expert.getUserId());
            List<CourseModule> modules = lessonDAO.findModules(expert.getUserId());
            String keyword = trim(request.getParameter("keyword"));
            Long courseId = parseFilterId(request.getParameter("courseId"), "Course");
            Long moduleId = parseFilterId(request.getParameter("moduleId"), "Module");
            int page = parsePage(request.getParameter("page"));

            int totalItems = lessonDAO.countLessons(
                    expert.getUserId(), keyword, courseId, moduleId);
            int totalPages = Math.max(1, (int) Math.ceil(totalItems / (double) PAGE_SIZE));
            page = Math.min(page, totalPages);
            List<ExpertLessonDTO> lessons = totalItems == 0
                    ? Collections.emptyList()
                    : lessonDAO.findLessons(expert.getUserId(), keyword, courseId, moduleId,
                            (page - 1) * PAGE_SIZE, PAGE_SIZE);

            request.setAttribute("statistics", statistics);
            request.setAttribute("courses", courses);
            request.setAttribute("modules", modules);
            request.setAttribute("lessons", lessons);
            request.setAttribute("keyword", keyword);
            request.setAttribute("selectedCourseId", courseId);
            request.setAttribute("selectedModuleId", moduleId);
            request.setAttribute("totalItems", totalItems);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("pageSize", PAGE_SIZE);
        } catch (IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
            return;
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load expert lesson list.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Không thể tải danh sách bài học.");
            return;
        }

        render(request, response, "expert/lesson-management");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!authorize(request, response, "EXPERT")) {
            return;
        }
        if (!"delete".equals(request.getParameter("action"))) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thao tác không hợp lệ.");
            return;
        }
        long lessonId;
        try {
            lessonId = Long.parseLong(request.getParameter("lessonId"));
            if (lessonId <= 0) throw new NumberFormatException();
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Bài học không hợp lệ.");
            return;
        }
        try {
            if (!lessonDAO.deleteLesson(lessonId, getCurrentUser(request).getUserId())) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "Bài học không tồn tại hoặc bạn không có quyền xóa.");
                return;
            }
            redirect(request, response, "/expert/lessons?deleted=1");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not delete expert lesson.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Không thể xóa bài học.");
        }
    }

    private Long parseFilterId(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            long parsed = Long.parseLong(value.trim());
            if (parsed > 0) {
                return parsed;
            }
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " không hợp lệ.", exception);
        }
        throw new IllegalArgumentException(fieldName + " không hợp lệ.");
    }

    private int parsePage(String value) {
        if (value == null || value.isBlank()) {
            return 1;
        }
        try {
            return Math.max(1, Integer.parseInt(value.trim()));
        } catch (NumberFormatException exception) {
            return 1;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
