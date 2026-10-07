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

    private static final int PAGE_SIZE = 6;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = request.getParameter("keyword");
        String category = request.getParameter("category");
        String instructor = request.getParameter("instructor");
        if (keyword == null) {
            keyword = "";
        }
        if (category == null) {
            category = "";
        }
        if (instructor == null) {
            instructor = "";
        }

        int page = parsePositiveInt(request.getParameter("page"), 1);

        List<Course> all = MockCourseData.getPublishedCourses();
        List<Course> filtered = new ArrayList<>();

        for (Course c : all) {
            boolean matchKeyword = keyword.isBlank()
                    || containsIgnoreCase(c.getTitle(), keyword)
                    || containsIgnoreCase(c.getCategoryName(), keyword)
                    || containsIgnoreCase(c.getDescription(), keyword);

            boolean matchCategory = category.isBlank()
                    || "all".equalsIgnoreCase(category)
                    || (c.getCategoryName() != null && c.getCategoryName().equalsIgnoreCase(category));

            boolean matchInstructor = instructor.isBlank()
                    || "all".equalsIgnoreCase(instructor)
                    || (c.getInstructorName() != null && c.getInstructorName().equalsIgnoreCase(instructor));

            if (matchKeyword && matchCategory && matchInstructor) {
                filtered.add(c);
            }
        }

        int totalItems = filtered.size();
        int totalPages = Math.max(1, (int) Math.ceil(totalItems / (double) PAGE_SIZE));
        if (page > totalPages) {
            page = totalPages;
        }

        int fromIndex = (page - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);
        List<Course> pageItems = fromIndex >= totalItems
                ? List.of()
                : filtered.subList(fromIndex, toIndex);

        int fromDisplay = totalItems == 0 ? 0 : fromIndex + 1;
        int toDisplay = toIndex;

        request.setAttribute("courses", pageItems);
        request.setAttribute("categories", MockCourseData.getCategories());
        request.setAttribute("instructors", MockCourseData.getPublishedInstructors());
        request.setAttribute("keyword", keyword);
        request.setAttribute("category", category);
        request.setAttribute("instructor", instructor);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("fromItem", fromDisplay);
        request.setAttribute("toItem", toDisplay);

        render(request, response, "course/public_list");
    }

    private static boolean containsIgnoreCase(String source, String keyword) {
        return source != null && source.toLowerCase().contains(keyword.toLowerCase());
    }

    private static int parsePositiveInt(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            return value > 0 ? value : fallback;
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }
}
