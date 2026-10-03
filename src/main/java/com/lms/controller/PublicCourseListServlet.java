package com.lms.controller;

import com.lms.mock.MockCourseData;
import com.lms.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Public Course List - Hưng (Course Registration)
@WebServlet(urlPatterns = {"/courses"})   
public class PublicCourseListServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // filter keyword + category – Hưng
        String keyword = request.getParameter("keyword");
        String category = request.getParameter("category");
        if (keyword == null) {
            keyword = "";
        }
        if (category == null) {
            category = "";
        }

        List<Course> all = MockCourseData.getPublishedCourses();
        List<Course> filtered = new ArrayList<>();

        for (Course c : all) {
            boolean matchKeyword = keyword.isBlank()
                    || (c.getTitle() != null
                        && c.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                    || (c.getCategoryName() != null
                        && c.getCategoryName().toLowerCase().contains(keyword.toLowerCase()));

            boolean matchCategory = category.isBlank()
                    || "all".equalsIgnoreCase(category)
                    || (c.getCategoryName() != null
                        && c.getCategoryName().equalsIgnoreCase(category));

            if (matchKeyword && matchCategory) {
                filtered.add(c);
            }
        }

        request.setAttribute("courses", filtered);
        request.setAttribute("categories", MockCourseData.getCategories());
        request.setAttribute("keyword", keyword);
        request.setAttribute("category", category);

        render(request, response, "course/public_list");
    }
}