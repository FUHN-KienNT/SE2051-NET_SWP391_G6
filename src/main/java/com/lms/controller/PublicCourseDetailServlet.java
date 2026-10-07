/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package com.lms.controller;

import com.lms.dao.CourseDAO;
import com.lms.mock.MockCourseData;
import com.lms.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

// Public Course Detail - Hưng (Course Registration)
@WebServlet(urlPatterns = {"/courses/detail"})
public class PublicCourseDetailServlet extends BaseServlet {

    private static final Logger LOGGER = Logger.getLogger(PublicCourseDetailServlet.class.getName());
    private final CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            redirect(request, response, "/courses");
            return;
        }

        Long courseId;
        try {
            courseId = Long.parseLong(idParam.trim());
        } catch (NumberFormatException e) {
            redirect(request, response, "/courses");
            return;
        }

        Course course;
        try {
            course = courseDAO.findPublishedCourseById(courseId)
                    .orElseGet(() -> MockCourseData.getPublishedCourseById(courseId));
        } catch (SQLException exception) {
            LOGGER.log(Level.WARNING, "Could not load the published course from the database.", exception);
            course = MockCourseData.getPublishedCourseById(courseId);
        }
        if (course == null) {
            request.setAttribute("error", "Không tìm thấy khóa học.");
            request.setAttribute("course", null);
        } else {
            enrichFromMockIfNeeded(course);
            request.setAttribute("course", course);
            request.setAttribute("error", null);
        }

        render(request, response, "course/public_detail");
    }

    private void enrichFromMockIfNeeded(Course course) {
        Course mock = MockCourseData.getPublishedCourseById(course.getCourseId());
        if (mock == null) {
            return;
        }
        if (course.getDescription() == null || course.getDescription().isBlank()) {
            course.setDescription(mock.getDescription());
        }
        if (course.getFullDescription() == null || course.getFullDescription().isBlank()) {
            course.setFullDescription(mock.getFullDescription());
        }
        if (course.getInstructorName() == null || course.getInstructorName().isBlank()) {
            course.setInstructorName(mock.getInstructorName());
        }
        if (course.getThumbnail() == null || course.getThumbnail().isBlank()) {
            course.setThumbnail(mock.getThumbnail());
        }
        if (course.getDeliveryMode() == null || course.getDeliveryMode().isBlank()) {
            course.setDeliveryMode(mock.getDeliveryMode());
        }
        if (course.getLearningObjectives() == null || course.getLearningObjectives().isEmpty()) {
            course.setLearningObjectives(mock.getLearningObjectives());
        }
        if (course.getTargetAudience() == null || course.getTargetAudience().isEmpty()) {
            course.setTargetAudience(mock.getTargetAudience());
        }
        if (course.getStudentCount() == 0) {
            course.setStudentCount(mock.getStudentCount());
        }
        if (course.getLessonCount() == 0) {
            course.setLessonCount(mock.getLessonCount());
        }
    }
}
