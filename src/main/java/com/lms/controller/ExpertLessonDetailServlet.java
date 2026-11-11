package com.lms.controller;

import com.lms.dao.ExpertLessonDAO;
import com.lms.model.Course;
import com.lms.model.CourseModule;
import com.lms.model.Lesson;
import com.lms.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet điều khiển trang Expert Lesson Detail (Xem / Sửa bài học).
 * URL: /expert/lesson/detail?id=...&mode=view|edit
 */
@WebServlet(urlPatterns = {"/expert/lesson/detail"})
public class ExpertLessonDetailServlet extends BaseServlet {

    private static final Logger LOGGER =
            Logger.getLogger(ExpertLessonDetailServlet.class.getName());
    private final ExpertLessonDAO lessonDAO = new ExpertLessonDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!authorize(request, response, "EXPERT")) {
            return;
        }

        User expert = getCurrentUser(request);
        long lessonId = parseLessonId(request, response);
        if (lessonId <= 0) {
            return;
        }

        String mode = request.getParameter("mode");
        boolean editMode = "edit".equalsIgnoreCase(mode);

        try {
            Optional<Lesson> optionalLesson = lessonDAO.findLessonDetail(lessonId, expert.getUserId());
            if (optionalLesson.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "Bài học không tồn tại hoặc bạn không có quyền truy cập.");
                return;
            }

            Lesson lesson = optionalLesson.get();
            List<Course> courses = lessonDAO.findCourses(expert.getUserId());
            List<CourseModule> modules = lessonDAO.findModulesByCourse(
                    lesson.getCourseId(), expert.getUserId());

            request.setAttribute("lesson", lesson);
            request.setAttribute("courses", courses);
            request.setAttribute("modules", modules);
            request.setAttribute("editMode", editMode);

            // Find course title for display
            for (Course course : courses) {
                if (course.getCourseId() == lesson.getCourseId()) {
                    request.setAttribute("courseTitle", course.getTitle());
                    break;
                }
            }
            // Find module title for display
            for (CourseModule module : modules) {
                if (module.getModuleId().equals(lesson.getModuleId())) {
                    request.setAttribute("moduleTitle", module.getTitle());
                    break;
                }
            }

            // Check for success/error messages from redirect after save
            String success = request.getParameter("success");
            if ("1".equals(success)) {
                request.setAttribute("successMessage", "Lưu bài học thành công!");
            }

        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load expert lesson detail.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Không thể tải chi tiết bài học.");
            return;
        }

        render(request, response, "expert/lesson-detail");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        if (!authorize(request, response, "EXPERT")) {
            return;
        }

        User expert = getCurrentUser(request);
        long lessonId = parseLessonId(request, response);
        if (lessonId <= 0) {
            return;
        }

        // Parse form fields
        String title = request.getParameter("title");
        String moduleIdStr = request.getParameter("moduleId");
        String orderIndexStr = request.getParameter("orderIndex");
        String content = request.getParameter("content");
        String videoUrl = request.getParameter("videoUrl");

        // Validate required fields
        if (title == null || title.trim().isEmpty()) {
            reloadWithError(request, response, lessonId, expert, "Tên bài học không được để trống.");
            return;
        }
        if (moduleIdStr == null || moduleIdStr.trim().isEmpty()) {
            reloadWithError(request, response, lessonId, expert, "Vui lòng chọn Module.");
            return;
        }

        long moduleId;
        int orderIndex;
        try {
            moduleId = Long.parseLong(moduleIdStr.trim());
            orderIndex = (orderIndexStr != null && !orderIndexStr.trim().isEmpty())
                    ? Integer.parseInt(orderIndexStr.trim()) : 1;
        } catch (NumberFormatException exception) {
            reloadWithError(request, response, lessonId, expert, "Dữ liệu không hợp lệ.");
            return;
        }

        try {
            boolean updated = lessonDAO.updateLesson(lessonId, expert.getUserId(),
                    title.trim(), moduleId, orderIndex,
                    content != null ? content : "",
                    videoUrl != null ? videoUrl.trim() : "");

            if (!updated) {
                reloadWithError(request, response, lessonId, expert,
                        "Không thể cập nhật bài học. Bài học không tồn tại hoặc bạn không có quyền.");
                return;
            }

            // Redirect to prevent double-submit (PRG pattern)
            redirect(request, response,
                    "/expert/lesson/detail?id=" + lessonId + "&mode=edit&success=1");

        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not update expert lesson.", exception);
            reloadWithError(request, response, lessonId, expert,
                    "Đã xảy ra lỗi khi lưu bài học. Vui lòng thử lại.");
        }
    }

    private long parseLessonId(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu tham số id bài học.");
            return -1;
        }
        try {
            long id = Long.parseLong(idParam.trim());
            if (id <= 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID bài học không hợp lệ.");
                return -1;
            }
            return id;
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID bài học không hợp lệ.");
            return -1;
        }
    }

    private void reloadWithError(HttpServletRequest request, HttpServletResponse response,
                                 long lessonId, User expert, String errorMessage)
            throws ServletException, IOException {
        try {
            Optional<Lesson> optionalLesson = lessonDAO.findLessonDetail(lessonId, expert.getUserId());
            if (optionalLesson.isPresent()) {
                Lesson lesson = optionalLesson.get();
                List<Course> courses = lessonDAO.findCourses(expert.getUserId());
                List<CourseModule> modules = lessonDAO.findModulesByCourse(
                        lesson.getCourseId(), expert.getUserId());
                request.setAttribute("lesson", lesson);
                request.setAttribute("courses", courses);
                request.setAttribute("modules", modules);
                for (Course course : courses) {
                    if (course.getCourseId() == lesson.getCourseId()) {
                        request.setAttribute("courseTitle", course.getTitle());
                        break;
                    }
                }
                for (CourseModule module : modules) {
                    if (module.getModuleId().equals(lesson.getModuleId())) {
                        request.setAttribute("moduleTitle", module.getTitle());
                        break;
                    }
                }
            }
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not reload lesson after error.", exception);
        }
        request.setAttribute("editMode", true);
        request.setAttribute("errorMessage", errorMessage);
        render(request, response, "expert/lesson-detail");
    }
}

