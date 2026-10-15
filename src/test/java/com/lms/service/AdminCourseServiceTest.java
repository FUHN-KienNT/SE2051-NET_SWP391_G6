package com.lms.service;

import com.lms.dao.AdminCourseDAO;
import com.lms.model.Course;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AdminCourseServiceTest {

    private Map<Long, Course> courseStore;
    private AdminCourseService service;

    @BeforeEach
    void setUp() {
        courseStore = new HashMap<>();
        Course c1 = new Course();
        c1.setCourseId(1L);
        c1.setTitle("Java Core");
        c1.setStatus("DRAFT");
        c1.setLessonCount(5);
        courseStore.put(1L, c1);

        Course c2 = new Course();
        c2.setCourseId(2L);
        c2.setTitle("Empty Course");
        c2.setStatus("DRAFT");
        c2.setLessonCount(0);
        courseStore.put(2L, c2);

        Course c3 = new Course();
        c3.setCourseId(3L);
        c3.setTitle("Web Design");
        c3.setStatus("PUBLISHED");
        c3.setLessonCount(10);
        courseStore.put(3L, c3);

        Course c4 = new Course();
        c4.setCourseId(4L);
        c4.setTitle("Python Inactive");
        c4.setStatus("INACTIVE");
        c4.setLessonCount(8);
        courseStore.put(4L, c4);

        AdminCourseDAO stubDAO = new AdminCourseDAO() {
            @Override
            public Optional<AdminCourseDAO.CourseRow> findById(long courseId) {
                Course c = courseStore.get(courseId);
                if (c == null) return Optional.empty();
                return Optional.of(new AdminCourseDAO.CourseRow(c, "inst@lms.com", 2, 0));
            }

            @Override
            public boolean updateStatus(long courseId, String status) {
                Course c = courseStore.get(courseId);
                if (c == null) return false;
                c.setStatus(status);
                return true;
            }
        };

        service = new AdminCourseService(stubDAO);
    }

    @Test
    @DisplayName("Publish course successfully when lessons > 0")
    void testPublishSuccess() throws Exception {
        AdminCourseService.StatusUpdateResult res = service.updateCourseStatus("1", "PUBLISHED");
        assertEquals("PUBLISHED", res.newStatus());
        assertEquals("PUBLISHED", courseStore.get(1L).getStatus());
        assertTrue(res.message().contains("Published course \"Java Core\""));
    }

    @Test
    @DisplayName("Publish course fails when lesson count is 0")
    void testPublishZeroLessonThrows() {
        UserServiceException ex = assertThrows(UserServiceException.class, () ->
                service.updateCourseStatus("2", "PUBLISHED")
        );
        assertEquals("Cannot publish a course without any lesson.", ex.getMessage());
    }

    @Test
    @DisplayName("Revert published course to Draft")
    void testRevertToDraft() throws Exception {
        AdminCourseService.StatusUpdateResult res = service.updateCourseStatus("3", "DRAFT");
        assertEquals("DRAFT", res.newStatus());
        assertEquals("DRAFT", courseStore.get(3L).getStatus());
        assertTrue(res.message().contains("Reverted course \"Web Design\" to Draft status"));
    }

    @Test
    @DisplayName("Reject course to INACTIVE")
    void testRejectCourse() throws Exception {
        AdminCourseService.StatusUpdateResult res = service.updateCourseStatus("1", "INACTIVE");
        assertEquals("INACTIVE", res.newStatus());
        assertEquals("INACTIVE", courseStore.get(1L).getStatus());
        assertTrue(res.message().contains("Rejected course \"Java Core\" (set to Inactive)"));
    }

    @Test
    @DisplayName("Revert inactive course to Draft so expert can edit and republish")
    void testInactiveToDraft() throws Exception {
        AdminCourseService.StatusUpdateResult res = service.updateCourseStatus("4", "DRAFT");
        assertEquals("DRAFT", res.newStatus());
        assertEquals("DRAFT", courseStore.get(4L).getStatus());
        assertTrue(res.message().contains("Reverted course \"Python Inactive\" to Draft status"));
    }

    @Test
    @DisplayName("Updating to identical status throws exception")
    void testSameStatusThrows() {
        UserServiceException ex = assertThrows(UserServiceException.class, () ->
                service.updateCourseStatus("3", "PUBLISHED")
        );
        assertEquals("Course is already PUBLISHED.", ex.getMessage());
    }

    @Test
    @DisplayName("Invalid status or invalid ID throws exception")
    void testInvalidStatusOrIdThrows() {
        assertThrows(UserServiceException.class, () -> service.updateCourseStatus("abc", "PUBLISHED"));
        assertThrows(UserServiceException.class, () -> service.updateCourseStatus("1", "INVALID_STATUS"));
        assertThrows(UserServiceException.class, () -> service.updateCourseStatus("999", "PUBLISHED"));
    }
}
