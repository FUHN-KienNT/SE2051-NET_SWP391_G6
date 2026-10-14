package com.lms;

import com.lms.dao.AdminCourseDAO;
import com.lms.model.Course;
import com.lms.model.Setting;
import com.lms.service.AdminCourseService;
import com.lms.service.UserServiceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AdminCourseServiceTest {

    @Test
    @DisplayName("AdminCourseService: Categories should load without throwing exception")
    void testGetCategories() {
        AdminCourseService service = new AdminCourseService();
        List<Setting> categories = service.getCategories();
        assertNotNull(categories, "Categories should not be null");
    }

    @Test
    @DisplayName("AdminCourseService: Search courses with pagination and filters")
    void testSearchCourses() throws UserServiceException, SQLException {
        AdminCourseService service = new AdminCourseService();
        AdminCourseService.CoursePage page = service.searchCourses("", "", "", "1");
        assertNotNull(page);
        assertTrue(page.currentPage() >= 1);
        assertNotNull(page.courses());
    }

    @Test
    @DisplayName("AdminCourseService: Invalid category ID throws UserServiceException")
    void testInvalidCategoryId() {
        AdminCourseService service = new AdminCourseService();
        assertThrows(UserServiceException.class, () -> {
            service.searchCourses("", "abc", "", "1");
        });
    }

    @Test
    @DisplayName("AdminCourseService: Invalid status throws UserServiceException")
    void testInvalidStatus() {
        AdminCourseService service = new AdminCourseService();
        assertThrows(UserServiceException.class, () -> {
            service.searchCourses("", "", "INVALID_STATUS", "1");
        });
    }

    @Test
    @DisplayName("AdminCourseService: Course not found throws not-found exception")
    void testCourseNotFound() {
        AdminCourseService service = new AdminCourseService();
        UserServiceException ex = assertThrows(UserServiceException.class, () -> {
            service.getCourseDetail("9999999");
        });
        assertTrue(ex.isNotFound(), "Exception should indicate not found");
    }

    @Test
    @DisplayName("AdminCourseDAO: CourseRow and ModuleRow getters work")
    void testRowGetters() {
        Course c = new Course();
        c.setCourseId(10L);
        c.setTitle("Test Title");

        AdminCourseDAO.CourseRow row = new AdminCourseDAO.CourseRow(c, "test@instructor.com", 2, 1);
        assertEquals(10L, row.getCourse().getCourseId());
        assertEquals("test@instructor.com", row.getInstructorEmail());
        assertEquals(2, row.getModuleCount());
        assertEquals(1, row.getQuizCount());

        AdminCourseDAO.ModuleRow mod = new AdminCourseDAO.ModuleRow(1L, "Module 1", 1, List.of("Lesson 1", "Lesson 2"));
        assertEquals(1L, mod.getModuleId());
        assertEquals("Module 1", mod.getTitle());
        assertEquals(1, mod.getOrderIndex());
        assertEquals(2, mod.getLessons().size());
    }
}
