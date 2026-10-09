package com.lms.mock;

import com.lms.dto.StudentCourseDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * Mock data cho màn hình "Khóa học của tôi" (Student My Courses).
 * <p>
 * Tập trung toàn bộ dữ liệu mẫu tại đây để dễ chỉnh sửa tên khóa học,
 * ảnh, giảng viên, tiến độ hoặc trạng thái mà không cần sửa JSP.
 * <p>
 * Sau này thay bằng: CourseDAO + CourseRegistrationDAO + LessonProgressDAO.
 */
public final class MockStudentCourseData {

    private MockStudentCourseData() {
    }

    /**
     * Trả về danh sách khóa học mà Student đã đăng ký.
     */
    public static List<StudentCourseDTO> getMyCourses() {
        List<StudentCourseDTO> list = new ArrayList<>();

        // ── Khóa học 1: Đang học ──
        StudentCourseDTO c1 = new StudentCourseDTO();
        c1.setCourseId(1L);
        c1.setTitle("Lập trình Web toàn diện với Java Servlet, JSP và MVC");
        c1.setThumbnail("assets/images/courses/my_java_web.jpg");
        c1.setExpertName("Nguyễn Văn An");
        c1.setCategoryName("Phát triển Web");
        c1.setTotalLessons(12);
        c1.setCompletedLessons(5);
        c1.setProgressPercent(Math.round(5f / 12 * 100));   // 42%
        c1.setStatus("Đang học");
        c1.setLastLessonId(6L);
        c1.setLastLessonTitle("Bài 6: Session & Cookie");
        list.add(c1);

        // ── Khóa học 2: Đang học ──
        StudentCourseDTO c2 = new StudentCourseDTO();
        c2.setCourseId(2L);
        c2.setTitle("Java Core từ cơ bản đến nâng cao");
        c2.setThumbnail("assets/images/courses/my_java_core.jpg");
        c2.setExpertName("Trần Minh Đức");
        c2.setCategoryName("Lập trình");
        c2.setTotalLessons(15);
        c2.setCompletedLessons(8);
        c2.setProgressPercent(Math.round(8f / 15 * 100));   // 53%
        c2.setStatus("Đang học");
        c2.setLastLessonId(9L);
        c2.setLastLessonTitle("Bài 9: Collections Framework");
        list.add(c2);

        // ── Khóa học 3: Chưa bắt đầu ──
        StudentCourseDTO c3 = new StudentCourseDTO();
        c3.setCourseId(3L);
        c3.setTitle("Cơ sở dữ liệu PostgreSQL");
        c3.setThumbnail("assets/images/courses/my_postgresql.jpg");
        c3.setExpertName("Lê Hoàng Nam");
        c3.setCategoryName("Cơ sở dữ liệu");
        c3.setTotalLessons(10);
        c3.setCompletedLessons(0);
        c3.setProgressPercent(0);
        c3.setStatus("Chưa bắt đầu");
        c3.setLastLessonId(null);
        c3.setLastLessonTitle(null);
        list.add(c3);

        // ── Khóa học 4: Đã hoàn thành ──
        StudentCourseDTO c4 = new StudentCourseDTO();
        c4.setCourseId(4L);
        c4.setTitle("HTML, CSS và Bootstrap thực chiến");
        c4.setThumbnail("assets/images/courses/my_html_css.jpg");
        c4.setExpertName("Phạm Thu Hà");
        c4.setCategoryName("Phát triển Web");
        c4.setTotalLessons(12);
        c4.setCompletedLessons(12);
        c4.setProgressPercent(100);
        c4.setStatus("Đã hoàn thành");
        c4.setLastLessonId(12L);
        c4.setLastLessonTitle("Bài 12: Triển khai dự án");
        list.add(c4);

        // ── Khóa học 5: Đã hoàn thành ──
        StudentCourseDTO c5 = new StudentCourseDTO();
        c5.setCourseId(5L);
        c5.setTitle("JavaScript nền tảng");
        c5.setThumbnail("assets/images/courses/my_javascript.jpg");
        c5.setExpertName("Nguyễn Minh Khoa");
        c5.setCategoryName("Lập trình");
        c5.setTotalLessons(10);
        c5.setCompletedLessons(10);
        c5.setProgressPercent(100);
        c5.setStatus("Đã hoàn thành");
        c5.setLastLessonId(10L);
        c5.setLastLessonTitle("Bài 10: Async & Promises");
        list.add(c5);

        return list;
    }
}
