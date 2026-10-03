package com.lms.controller;

import com.lms.mock.MockCourseData;
import com.lms.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

// Public Course List - Hưng (Course Registration)
@WebServlet(urlPatterns = {"/public-courses"})
public class PublicCourseListServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Course> courses = MockCourseData.getPublishedCourses();
        request.setAttribute("courses", courses);
        request.setAttribute("categories", MockCourseData.getCategories());
        render(request, response, "course/public_list");
    }
}
