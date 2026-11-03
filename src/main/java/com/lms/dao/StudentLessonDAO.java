package com.lms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lms.dto.LessonViewDTO;
import com.lms.dto.StudentLessonDTO;
import com.lms.dto.StudentModuleDTO;

public class StudentLessonDAO extends DBContext {

    public boolean isCourseOwnedByExpert(long courseId, long expertId) throws SQLException {
        String sql = "SELECT 1 FROM course WHERE course_id = ? AND created_by = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, courseId);
            statement.setLong(2, expertId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public Optional<LessonViewDTO> loadCourse(long courseId, Long requestedLessonId, long studentId)
            throws SQLException {
        String sql = """
                SELECT c.course_id, c.title AS course_title,
                       category.setting_name AS category_name,
                       instructor.full_name AS instructor_name,
                       m.module_id, m.title AS module_title, m.order_index AS module_order,
                       l.lesson_id, l.title AS lesson_title, l.order_index AS lesson_order,
                       l.content, l.video_url, COALESCE(progress.status, 'NOT_STARTED') AS progress_status
                FROM course c
                JOIN setting category ON category.setting_id = c.category_id
                    AND category.setting_type = 'CATEGORY'
                JOIN "user" instructor ON instructor.user_id = c.created_by
                JOIN module m ON m.course_id = c.course_id
                JOIN lesson l ON l.module_id = m.module_id AND l.course_id = c.course_id
                LEFT JOIN lesson_progress progress ON progress.lesson_id = l.lesson_id
                    AND progress.user_id = ?
                WHERE c.course_id = ?
                ORDER BY m.order_index, m.module_id, l.order_index, l.lesson_id
                """;

        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);
            statement.setLong(2, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                LessonViewDTO view = null;
                List<StudentModuleDTO> modules = new ArrayList<>();
                List<StudentLessonDTO> lessons = new ArrayList<>();
                StudentModuleDTO currentModule = null;

                while (resultSet.next()) {
                    if (view == null) {
                        view = new LessonViewDTO();
                        view.setCourseId(resultSet.getLong("course_id"));
                        view.setCourseTitle(resultSet.getString("course_title"));
                        view.setCategoryName(resultSet.getString("category_name"));
                        view.setCategoryTag(resultSet.getString("category_name"));
                    }

                    long moduleId = resultSet.getLong("module_id");
                    if (currentModule == null || currentModule.getModuleId() != moduleId) {
                        currentModule = new StudentModuleDTO();
                        currentModule.setModuleId(moduleId);
                        currentModule.setCourseId(courseId);
                        currentModule.setModuleNumber(resultSet.getInt("module_order"));
                        currentModule.setOrderIndex(resultSet.getInt("module_order"));
                        currentModule.setTitle(resultSet.getString("module_title"));
                        modules.add(currentModule);
                    }

                    StudentLessonDTO lesson = new StudentLessonDTO();
                    lesson.setLessonId(resultSet.getLong("lesson_id"));
                    lesson.setModuleId(moduleId);
                    lesson.setCourseId(courseId);
                    lesson.setModuleTitle(currentModule.getTitle());
                    lesson.setTitle(resultSet.getString("lesson_title"));
                    lesson.setOrderIndex(resultSet.getInt("lesson_order"));
                    lesson.setVideoUrl(resultSet.getString("video_url"));
                    lesson.setContentHtml(resultSet.getString("content"));
                    lesson.setExpertName(resultSet.getString("instructor_name"));
                    lesson.setCategoryTag(resultSet.getString("category_name"));
                    String progressStatus = resultSet.getString("progress_status");
                    lesson.setStatus(toDisplayStatus(progressStatus));
                    lesson.setCompleted("COMPLETED".equals(progressStatus));
                    currentModule.addLesson(lesson);
                    lessons.add(lesson);
                }

                if (view == null) {
                    return Optional.empty();
                }

                view.setModules(modules);
                int currentIndex = findCurrentLessonIndex(lessons, requestedLessonId);
                StudentLessonDTO currentLesson = lessons.get(currentIndex);
                view.setCurrentLesson(currentLesson);
                view.setPrevLesson(currentIndex > 0 ? lessons.get(currentIndex - 1) : null);
                view.setNextLesson(currentIndex + 1 < lessons.size() ? lessons.get(currentIndex + 1) : null);
                for (StudentModuleDTO module : modules) {
                    module.setExpanded(module.getModuleId().equals(currentLesson.getModuleId()));
                }
                view.recalculateProgress();
                return Optional.of(view);
            }
        }
    }

    public boolean toggleComplete(long studentId, long lessonId) throws SQLException {
        String sql = """
                INSERT INTO lesson_progress (user_id, lesson_id, status, completed_at)
                VALUES (?, ?, 'COMPLETED', CURRENT_TIMESTAMP)
                ON CONFLICT (user_id, lesson_id) DO UPDATE SET
                    status = CASE WHEN lesson_progress.status = 'COMPLETED'
                                  THEN 'IN_PROGRESS' ELSE 'COMPLETED' END,
                    completed_at = CASE WHEN lesson_progress.status = 'COMPLETED'
                                        THEN NULL ELSE CURRENT_TIMESTAMP END
                RETURNING status
                """;
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);
            statement.setLong(2, lessonId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && "COMPLETED".equals(resultSet.getString("status"));
            }
        }
    }

    private int findCurrentLessonIndex(List<StudentLessonDTO> lessons, Long requestedLessonId) {
        if (requestedLessonId != null) {
            for (int index = 0; index < lessons.size(); index++) {
                if (lessons.get(index).getLessonId().equals(requestedLessonId)) {
                    return index;
                }
            }
        }
        for (int index = 0; index < lessons.size(); index++) {
            if (!lessons.get(index).isCompleted()) {
                return index;
            }
        }
        return 0;
    }

    private String toDisplayStatus(String status) {
        return switch (status) {
            case "COMPLETED" ->
                "Đã hoàn thành";
            case "IN_PROGRESS" ->
                "Đang học";
            default ->
                "Chưa bắt đầu";
        };
    }
}
