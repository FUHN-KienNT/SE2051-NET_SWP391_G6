package com.lms.mock;

import com.lms.model.Course;

import java.util.ArrayList;
import java.util.List;

/**
 * Mock data cho Expert Dashboard.
 * Sau này có thể thay thế bằng CourseDAO.getCoursesByExpert(expertId).
 */
public final class MockCourseData {

    private MockCourseData() {
    }

    /**
     * Trả về danh sách khóa học mẫu của Expert.
     */
    public static List<Course> getCourses() {
        List<Course> courses = new ArrayList<>();

        // Course 1 - PUBLISHED
        Course c1 = new Course();
        c1.setCourseId(1L);
        c1.setCategoryId(1L);
        c1.setCategoryName("Lập trình Java Web");
        c1.setTitle("Xây dựng ứng dụng Web với Java Servlet & JSP");
        c1.setStatus("PUBLISHED");
        c1.setLessonCount(24);
        c1.setStudentCount(92);
        c1.setCreatedDate("02/10/2026");
        c1.setThumbnail("assets/images/courses/course_java_web.jpg");
        c1.setCreatedBy(3L);
        courses.add(c1);

        // Course 2 - PENDING
        Course c2 = new Course();
        c2.setCourseId(2L);
        c2.setCategoryId(2L);
        c2.setCategoryName("Cơ sở dữ liệu");
        c2.setTitle("Thiết kế cơ sở dữ liệu quan hệ với PostgreSQL");
        c2.setStatus("PENDING");
        c2.setLessonCount(18);
        c2.setStudentCount(0);
        c2.setCreatedDate("01/10/2026");
        c2.setThumbnail("assets/images/courses/course_postgresql.jpg");
        c2.setCreatedBy(3L);
        courses.add(c2);

        // Course 3 - DRAFT
        Course c3 = new Course();
        c3.setCourseId(3L);
        c3.setCategoryId(3L);
        c3.setCategoryName("Lập trình cơ bản");
        c3.setTitle("Lập trình Java Web cơ bản");
        c3.setStatus("DRAFT");
        c3.setLessonCount(12);
        c3.setStudentCount(0);
        c3.setCreatedDate("28/09/2026");
        c3.setThumbnail("assets/images/courses/course_java_basic.jpg");
        c3.setCreatedBy(3L);
        courses.add(c3);

        // Course 4 - PUBLISHED
        Course c4 = new Course();
        c4.setCourseId(4L);
        c4.setCategoryId(4L);
        c4.setCategoryName("DevOps & Testing");
        c4.setTitle("Kiểm thử tự động & Tích hợp liên tục cho Java");
        c4.setStatus("PUBLISHED");
        c4.setLessonCount(16);
        c4.setStudentCount(64);
        c4.setCreatedDate("25/09/2026");
        c4.setThumbnail("assets/images/courses/course_devops.jpg");
        c4.setCreatedBy(3L);
        courses.add(c4);

        // Course 5 - REJECTED
        Course c5 = new Course();
        c5.setCourseId(5L);
        c5.setCategoryId(5L);
        c5.setCategoryName("Khoa học máy tính");
        c5.setTitle("Thuật toán và Cấu trúc dữ liệu nâng cao");
        c5.setStatus("REJECTED");
        c5.setLessonCount(10);
        c5.setStudentCount(0);
        c5.setCreatedDate("20/09/2026");
        c5.setThumbnail("assets/images/courses/course_algorithms.jpg");
        c5.setRejectionReason("Cần bổ sung thêm tài liệu bài giảng tuần 4");
        c5.setCreatedBy(3L);
        courses.add(c5);

        return courses;
    }

    /** Đếm số khóa học theo status */
    public static long countByStatus(List<Course> courses, String status) {
        return courses.stream().filter(c -> status.equals(c.getStatus())).count();
    }

    /** Tổng số học viên */
    public static int totalStudents(List<Course> courses) {
        return courses.stream().mapToInt(Course::getStudentCount).sum();
    }
}
