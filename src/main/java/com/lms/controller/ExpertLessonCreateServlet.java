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

@WebServlet(urlPatterns = {"/expert/lesson/create"})
public class ExpertLessonCreateServlet extends BaseServlet {

    private static final Logger LOGGER =
            Logger.getLogger(ExpertLessonCreateServlet.class.getName());
    private final ExpertLessonDAO lessonDAO = new ExpertLessonDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!authorize(request, response, "EXPERT")) {
            return;
        }

        User expert = getCurrentUser(request);
        try {
            List<Course> courses = lessonDAO.findCourses(expert.getUserId());
            List<CourseModule> modules = lessonDAO.findModules(expert.getUserId());
            Lesson lesson = new Lesson();
            lesson.setTitle("");
            lesson.setOrderIndex(1);

            String courseIdParameter = request.getParameter("courseId");
            if (courseIdParameter != null && !courseIdParameter.isBlank()) {
                long courseId = parsePositiveId(courseIdParameter);
                if (courses.stream().noneMatch(course -> course.getCourseId() == courseId)) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                            "Khóa học không hợp lệ.");
                    return;
                }
                lesson.setCourseId(courseId);
                modules.removeIf(module -> module.getCourseId() != courseId);
            }

            request.setAttribute("lesson", lesson);
            request.setAttribute("courses", courses);
            request.setAttribute("modules", modules);
            request.setAttribute("editMode", true);
            request.setAttribute("createMode", true);
            request.setAttribute("createModule", false);
            request.setAttribute("newModuleTitle", "");
            render(request, response, "expert/lesson-detail");
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Khóa học không hợp lệ.");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load data for creating an expert lesson.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Không thể tải dữ liệu tạo bài học.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!authorize(request, response, "EXPERT")) {
            return;
        }

        User expert = getCurrentUser(request);
        String title = trim(request.getParameter("title"));
        String courseIdParameter = trim(request.getParameter("courseId"));
        String moduleIdParameter = trim(request.getParameter("moduleId"));
        boolean createModule = "true".equals(request.getParameter("createModule"));
        String newModuleTitle = trim(request.getParameter("newModuleTitle"));
        String orderIndexParameter = trim(request.getParameter("orderIndex"));
        String content = request.getParameter("content");
        String videoUrl = trim(request.getParameter("videoUrl"));

        long courseId;
        long moduleId = 0;
        int orderIndex;
        try {
            courseId = parsePositiveId(courseIdParameter);
            if (!createModule) {
                moduleId = parsePositiveId(moduleIdParameter);
            }
            orderIndex = Integer.parseInt(orderIndexParameter);
            if (orderIndex < 1) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException exception) {
            renderWithError(request, response, expert,
                    courseIdParameter, moduleIdParameter, orderIndexParameter, title,
                    content, videoUrl, createModule, newModuleTitle,
                    "Vui lòng chọn khóa học, Module và thứ tự hợp lệ.");
            return;
        }
        if (createModule && newModuleTitle.isEmpty()) {
            renderWithError(request, response, expert,
                    courseIdParameter, moduleIdParameter, orderIndexParameter, title,
                    content, videoUrl, true, newModuleTitle, "Tên Module không được để trống.");
            return;
        }
        if (createModule && newModuleTitle.length() > 200) {
            renderWithError(request, response, expert,
                    courseIdParameter, moduleIdParameter, orderIndexParameter, title,
                    content, videoUrl, true, newModuleTitle,
                    "Tên Module không được vượt quá 200 ký tự.");
            return;
        }
        if (title.isEmpty()) {
            renderWithError(request, response, expert,
                    courseIdParameter, moduleIdParameter, orderIndexParameter, title,
                    content, videoUrl, createModule, newModuleTitle,
                    "Tên bài học không được để trống.");
            return;
        }
        if (title.length() > 200) {
            renderWithError(request, response, expert,
                    courseIdParameter, moduleIdParameter, orderIndexParameter, title,
                    content, videoUrl, createModule, newModuleTitle,
                    "Tên bài học không được vượt quá 200 ký tự.");
            return;
        }

        try {
            Optional<Long> lessonId = createModule
                    ? lessonDAO.createLessonInNewModule(expert.getUserId(), courseId,
                            newModuleTitle, title, orderIndex, content == null ? "" : content, videoUrl)
                    : lessonDAO.createLesson(expert.getUserId(), courseId, moduleId, title,
                            orderIndex, content == null ? "" : content, videoUrl);
            if (lessonId.isEmpty()) {
                renderWithError(request, response, expert,
                        courseIdParameter, moduleIdParameter, orderIndexParameter, title,
                        content, videoUrl, createModule, newModuleTitle,
                        "Không thể tạo bài học. Vui lòng kiểm tra khóa học và Module.");
                return;
            }
            redirect(request, response, "/expert/lessons?created=1");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not create expert lesson.", exception);
            renderWithError(request, response, expert,
                    courseIdParameter, moduleIdParameter, orderIndexParameter, title,
                    content, videoUrl, createModule, newModuleTitle,
                    "Không thể lưu bài học. Thứ tự có thể đã được sử dụng trong Module.");
        }
    }

    private void renderWithError(HttpServletRequest request, HttpServletResponse response,
                                 User expert, String courseIdParameter, String moduleIdParameter,
                                 String orderIndexParameter, String title, String content,
                                 String videoUrl, boolean createModule, String newModuleTitle,
                                 String errorMessage)
            throws ServletException, IOException {
        try {
            List<Course> courses = lessonDAO.findCourses(expert.getUserId());
            List<CourseModule> modules = lessonDAO.findModules(expert.getUserId());
            Lesson lesson = new Lesson();
            lesson.setTitle(title);
            lesson.setContent(content == null ? "" : content);
            lesson.setVideoUrl(videoUrl);
            setLongValue(lesson::setCourseId, courseIdParameter);
            setLongValue(lesson::setModuleId, moduleIdParameter);
            try {
                lesson.setOrderIndex(Integer.parseInt(orderIndexParameter));
            } catch (NumberFormatException exception) {
                lesson.setOrderIndex(1);
            }
            request.setAttribute("lesson", lesson);
            request.setAttribute("courses", courses);
            request.setAttribute("modules", modules);
            request.setAttribute("editMode", true);
            request.setAttribute("createMode", true);
            request.setAttribute("createModule", createModule);
            request.setAttribute("newModuleTitle", newModuleTitle);
            request.setAttribute("errorMessage", errorMessage);
            render(request, response, "expert/lesson-detail");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not reload create lesson form after error.", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Không thể tải lại biểu mẫu tạo bài học.");
        }
    }

    private long parsePositiveId(String value) {
        long id = Long.parseLong(value);
        if (id <= 0) {
            throw new NumberFormatException();
        }
        return id;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private void setLongValue(java.util.function.Consumer<Long> setter, String value) {
        try {
            setter.accept(parsePositiveId(value));
        } catch (NumberFormatException ignored) {
            // Invalid selection is shown as unselected when redisplaying the form.
        }
    }
}
