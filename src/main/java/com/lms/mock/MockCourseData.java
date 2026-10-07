package com.lms.mock;

import com.lms.model.Course;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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
        c1.setDescription("Học cách xây dựng ứng dụng web MVC với Jakarta Servlet, JSP và Bootstrap.");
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
        c4.setDescription("Làm chủ quy trình CI/CD với Jenkins, JUnit 5 và Docker cho dự án Java.");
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
    
    /**
     * Added by Hưng – Public Course Detail
     * Tìm 1 course PUBLISHED theo id. Không thấy trả về null.
     */
    public static Course getPublishedCourseById(Long courseId) {
        if (courseId == null) {
            return null;
        }
        for (Course course : getPublishedCourses()) {
            if (courseId.equals(course.getCourseId())) {
                return course;
            }
        }
        return null;
    }

    /**
     * Khóa học công khai cho guest: catalog 24 khóa (6 khóa mẫu lặp để phân trang).
     */
    public static List<Course> getPublishedCourses() {
        Course[] templates = {
                publishedCourse(1L, 1L, "Lập trình Java Web",
                        "Lập trình Web toàn diện với Java Servlet, JSP & MVC",
                        "assets/images/courses/java-web.jpg",
                        "ThS. Nguyễn Văn Expert",
                        12, 45, 350,
                        "Nắm vững kiến trúc MVC, làm chủ Servlet Lifecycle, xử lý Request/Response, Session, Cookie, Filter, JSTL và tích hợp cơ sở dữ liệu PostgreSQL vào dự án thực chiến chuẩn doanh nghiệp."),
                publishedCourse(2L, 2L, "Cơ sở dữ liệu",
                        "Thiết kế cơ sở dữ liệu quan hệ với PostgreSQL",
                        "assets/images/courses/postgresql.jpg",
                        "Data Specialist",
                        18, 0, 76,
                        "Thiết kế lược đồ quan hệ chuẩn hóa 3NF, truy vấn SQL tối ưu, Indexing và quản lý transaction trong..."),
                publishedCourse(6L, 6L, "Java Frameworks",
                        "Lập trình RESTful API với Spring Boot & Hibernate",
                        "assets/images/courses/spring-boot.jpg",
                        "Senior Architect",
                        32, 0, 110,
                        "Xây dựng Backend chuẩn RESTful API, bảo mật Spring Security, JWT, tích hợp Microservices và..."),
                publishedCourse(4L, 4L, "DevOps & Testing",
                        "Kiểm thử tự động & Tích hợp liên tục CI/CD cho Java",
                        "assets/images/courses/java-cicd.jpg",
                        "DevOps Engineer",
                        16, 0, 64,
                        "Làm chủ quy trình CI/CD với Jenkins, JUnit 5, Mockito và đóng gói Docker container trên khai t..."),
                publishedCourse(5L, 5L, "Khoa học máy tính",
                        "Thuật toán và Cấu trúc dữ liệu nâng cao",
                        "assets/images/courses/algorithms.jpg",
                        "CS Professor",
                        20, 0, 85,
                        "Luyện tư duy phân tích độ phức tạp thuật toán (Olog n), cây nhị phân cân bằng AVL, đồ thị Dijkstra và..."),
                publishedCourse(7L, 3L, "Lập trình cơ bản",
                        "Lập trình Java cơ bản cho người mới bắt đầu",
                        "assets/images/courses/java-basic.jpg",
                        "Senior Mentor",
                        12, 0, 150,
                        "Nền tảng cú pháp Java vững chắc, 4 tính chất OOP cốt lõi, xử lý ngoại lệ và lập trình hướng đối tượng...")
        };

        List<Course> published = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            Course template = templates[i % templates.length];
            if (i < templates.length) {
                applyPublicDetails(template);
                published.add(template);
                continue;
            }
            Course extra = copyCourse(template);
            extra.setCourseId(100L + i);
            extra.setTitle(template.getTitle() + " - Phần " + ((i / templates.length) + 1));
            applyPublicDetails(extra);
            published.add(extra);
        }
        return published;
    }

    public static List<String> getPublishedInstructors() {
        Set<String> unique = new LinkedHashSet<>();
        for (Course course : getPublishedCourses()) {
            if (course.getInstructorName() != null && !course.getInstructorName().isBlank()) {
                unique.add(course.getInstructorName());
            }
        }
        return new ArrayList<>(unique);
    }

    private static Course publishedCourse(long id, long categoryId, String category, String title,
            String thumbnail, String instructor, int lessons, int hours, int students, String description) {
        Course course = new Course();
        course.setCourseId(id);
        course.setCategoryId(categoryId);
        course.setCategoryName(category);
        course.setTitle(title);
        course.setStatus("PUBLISHED");
        course.setLessonCount(lessons);
        course.setDurationHours(hours);
        course.setStudentCount(students);
        course.setThumbnail(thumbnail);
        course.setInstructorName(instructor);
        course.setDescription(description);
        course.setDeliveryMode("Trực tuyến");
        course.setCreatedBy(3L);
        return course;
    }

    private static void applyPublicDetails(Course course) {
        Long id = course.getCourseId();
        long baseId = (id != null && id >= 100) ? templatesBaseId(course) : (id == null ? 0 : id);

        if (baseId == 1L) {
            course.setFullDescription("Khóa học Lập trình Web toàn diện với Java Servlet, JSP & MVC được thiết kế bám sát chuẩn kiến trúc phần mềm doanh nghiệp, dẫn dắt học viên từ nền tảng giao thức mạng HTTP, cách thức web server Tomcat tiếp nhận và phân phối request, đến việc xây dựng toàn bộ mô hình MVC hoàn chỉnh bằng công nghệ lõi Java Servlet & JSP.");
            course.setLearningObjectives(List.of(
                    "Hiểu sâu cơ chế hoạt động của Web Container Tomcat và giao thức HTTP/HTTPS.",
                    "Làm chủ vòng đời Servlet (Lifecycle), xử lý HttpServletRequest & HttpServletResponse.",
                    "Thành thạo JSP, Expression Language (EL) và thư viện thẻ chuẩn JSTL.",
                    "Xây dựng mô hình MVC (Model View Controller) chuẩn mực, tách bạch rõ ràng các lớp logic.",
                    "Quản trị Session, Cookie, tạo bộ lọc Filter xác thực phân quyền và bảo mật ứng dụng.",
                    "Tích hợp CSDL PostgreSQL chuyên nghiệp với BaseDAO, PreparedStatement và JDBC Pool."
            ));
            course.setTargetAudience(List.of(
                    "Sinh viên chuyên ngành CNTT / Phần mềm: Cần nắm vững kiến thức lập trình Web nền tảng với Java cho các môn học chuyên ngành và đồ án tốt nghiệp.",
                    "Lập trình viên mới bắt đầu với Java Backend: Đã có kiến thức Java Core và muốn chuyển hướng phát triển các ứng dụng Web doanh nghiệp thực tế.",
                    "Người chuẩn bị học Spring Framework / Spring Boot: Muốn thấu hiểu bản chất hoạt động cốt lõi của Web Container và MVC, chuẩn trước khi tiếp cận các framework tự động hóa cao cấp."
            ));
            return;
        }

        course.setFullDescription(course.getDescription());
        course.setLearningObjectives(List.of(
                "Nắm vững kiến thức nền tảng và thuật ngữ chuyên môn của khóa học.",
                "Áp dụng được các kỹ năng đã học vào bài tập và mini-project thực tế.",
                "Tự tin triển khai, kiểm thử và trình bày sản phẩm cuối khóa."
        ));
        course.setTargetAudience(List.of(
                "Sinh viên CNTT muốn bổ sung kỹ năng chuyên sâu theo đúng lộ trình đào tạo.",
                "Người đi làm cần cập nhật công nghệ và thực hành theo chuẩn doanh nghiệp.",
                "Học viên đã có kiến thức nền và muốn hệ thống hóa lại trước khi học nâng cao."
        ));
    }

    private static long templatesBaseId(Course course) {
        String title = course.getTitle() == null ? "" : course.getTitle();
        if (title.contains("Servlet")) {
            return 1L;
        }
        if (title.contains("PostgreSQL")) {
            return 2L;
        }
        if (title.contains("Spring Boot")) {
            return 6L;
        }
        if (title.contains("CI/CD")) {
            return 4L;
        }
        if (title.contains("Thuật toán")) {
            return 5L;
        }
        return 7L;
    }

    private static Course copyCourse(Course source) {
        Course course = new Course();
        course.setCourseId(source.getCourseId());
        course.setCategoryId(source.getCategoryId());
        course.setCategoryName(source.getCategoryName());
        course.setTitle(source.getTitle());
        course.setStatus(source.getStatus());
        course.setLessonCount(source.getLessonCount());
        course.setDurationHours(source.getDurationHours());
        course.setStudentCount(source.getStudentCount());
        course.setThumbnail(source.getThumbnail());
        course.setInstructorName(source.getInstructorName());
        course.setDescription(source.getDescription());
        course.setFullDescription(source.getFullDescription());
        course.setDeliveryMode(source.getDeliveryMode());
        course.setLearningObjectives(new ArrayList<>(source.getLearningObjectives()));
        course.setTargetAudience(new ArrayList<>(source.getTargetAudience()));
        course.setCreatedBy(source.getCreatedBy());
        return course;
    }

    /**
     * Danh sách category unique từ khóa học PUBLISHED (phục vụ filter).
     */
    public static List<String> getPublishedCategories() {
        Set<String> unique = new LinkedHashSet<>();
        for (Course course : getPublishedCourses()) {
            if (course.getCategoryName() != null && !course.getCategoryName().isBlank()) {
                unique.add(course.getCategoryName());
            }
        }
        return new ArrayList<>(unique);
    }

    public static List<String> getCategories() {
        return getPublishedCategories();
    }

    /** Đếm số khóa học theo status */
    public static long countByStatus(List<Course> courses, String status) {
        return courses.stream().filter(c -> status.equals(c.getStatus())).count();
    }

    /** Tổng số học viên */
    public static int totalStudents(List<Course> courses) {
        return courses.stream().mapToInt(Course::getStudentCount).sum();
    }

    /**
     * Trả về danh sách khóa học học viên đang học (Student Home).
     */
    public static List<Course> getLearningCourses() {
        List<Course> list = new ArrayList<>();

        Course c1 = new Course();
        c1.setCourseId(101L);
        c1.setTitle("Xây dựng ứng dụng Web với Java Servlet & JSP");
        c1.setCategoryName("Lập trình Java Web");
        c1.setInstructorName("Expert Instructor");
        c1.setProgress(65);
        c1.setCompletedLessons(6);
        c1.setTotalLessons(10);
        c1.setStatus("Đang học");
        c1.setThumbnail("/assets/images/courses/course_java_web.jpg");
        list.add(c1);

        Course c2 = new Course();
        c2.setCourseId(102L);
        c2.setTitle("Thiết kế cơ sở dữ liệu quan hệ với PostgreSQL");
        c2.setCategoryName("Cơ sở dữ liệu");
        c2.setInstructorName("Data Specialist");
        c2.setProgress(40);
        c2.setCompletedLessons(4);
        c2.setTotalLessons(10);
        c2.setStatus("Đang học");
        c2.setThumbnail("/assets/images/courses/course_postgresql.jpg");
        list.add(c2);

        Course c3 = new Course();
        c3.setCourseId(103L);
        c3.setTitle("Lập trình RESTful API với Spring Boot & Microservices");
        c3.setCategoryName("Java Frameworks");
        c3.setInstructorName("Senior Architect");
        c3.setProgress(20);
        c3.setCompletedLessons(2);
        c3.setTotalLessons(10);
        c3.setStatus("Đang học");
        c3.setThumbnail("/assets/images/courses/course_spring_boot.jpg");
        list.add(c3);

        return list;
    }

    /**
     * Trả về danh sách khóa học đề xuất cho học viên (Student Home).
     */
    public static List<Course> getRecommendedCourses() {
        List<Course> list = new ArrayList<>();

        Course c1 = new Course();
        c1.setCourseId(201L);
        c1.setTitle("Kiểm thử tự động & Tích hợp liên tục CI/CD cho Java");
        c1.setCategoryName("DevOps & Testing");
        c1.setRating(4.9);
        c1.setReviewCount(120);
        c1.setLessonCount(16);
        c1.setDescription("Làm chủ quy trình CI/CD với Jenkins, JUnit 5, Mockito và Docker trong môi trường Java Enterprise.");
        c1.setThumbnail("/assets/images/courses/course_devops.jpg");
        list.add(c1);

        Course c2 = new Course();
        c2.setCourseId(202L);
        c2.setTitle("Thuật toán và Cấu trúc dữ liệu nâng cao");
        c2.setCategoryName("Khoa học máy tính");
        c2.setRating(4.8);
        c2.setReviewCount(85);
        c2.setLessonCount(20);
        c2.setDescription("Luyện tư duy phân tích độ phức tạp thuật toán, cây nhị phân cân bằng, AVL, đồ thị và quy hoạch động.");
        c2.setThumbnail("/assets/images/courses/course_algorithms.jpg");
        list.add(c2);

        Course c3 = new Course();
        c3.setCourseId(203L);
        c3.setTitle("Lập trình Java cơ bản cho người mới bắt đầu");
        c3.setCategoryName("Lập trình cơ bản");
        c3.setRating(5.0);
        c3.setReviewCount(240);
        c3.setLessonCount(12);
        c3.setDescription("Nền tảng cú pháp Java vững chắc, 4 tính chất OOP cốt lõi và tư duy xử lý ngoại lệ bài bản.");
        c3.setThumbnail("/assets/images/courses/course_java_basic.jpg");
        list.add(c3);

        return list;
    }
}
