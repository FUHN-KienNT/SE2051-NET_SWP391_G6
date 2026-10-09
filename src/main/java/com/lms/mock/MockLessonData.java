package com.lms.mock;

import com.lms.dto.LessonViewDTO;
import com.lms.dto.StudentLessonDTO;
import com.lms.dto.StudentModuleDTO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mock data tập trung cho màn hình học bài (Lesson View - Student).
 * <p>
 * Lưu trữ đầy đủ thông tin khóa học, module, bài học, video và nội dung bài
 * giảng phong phú
 * cho toàn bộ 5 khóa học trong hệ thống.
 */
public final class MockLessonData {

    private static final Map<Long, CourseDataHolder> COURSE_STORE = new ConcurrentHashMap<>();

    static {
        initData();
    }

    private MockLessonData() {
    }

    /**
     * Khởi tạo dữ liệu mẫu ban đầu cho cả 5 khóa học.
     */
    public static synchronized void initData() {
        COURSE_STORE.clear();

        initCourse1();

        initCourse2();

        initCourse3();

        initCourse4();

        initCourse5();
    }

    /* ── Initializers ── */

    private static void initCourse1() {
        CourseDataHolder c = new CourseDataHolder();
        c.courseId = 1L;
        c.courseTitle = "Lập trình Web toàn diện với Java Servlet, JSP & MVC";
        c.categoryName = "MVC & Java";
        c.categoryTag = "Kiến trúc dự án";

        // Module 1
        StudentModuleDTO m1 = createModule(1L, 1L, 1, "Tổng quan kiến trúc Web & Servlet", 1);
        m1.addLesson(createLesson(1L, 1L, 1L, m1.getTitle(), "Bài 1: Giới thiệu HTTP Protocol & Web Container Tomcat",
                "15:20", 1, "Đã hoàn thành", true, "https://www.youtube.com/embed/dQw4w9WgXcQ",
                "Video giới thiệu giao thức HTTP và Tomcat", "15:20", "ThS. Nguyễn Văn Expert", "Kiến trúc Web",
                buildLesson1_1_Content()));
        m1.addLesson(createLesson(2L, 1L, 1L, m1.getTitle(),
                "Bài 2: Cài đặt JDK 17, Eclipse/IntelliJ & Apache Tomcat 10", "22:45", 2, "Đã hoàn thành", true,
                "https://www.youtube.com/embed/dQw4w9WgXcQ", "Hướng dẫn cài đặt môi trường phát triển Java Web",
                "22:45", "ThS. Nguyễn Văn Expert", "Môi trường phát triển", buildLesson1_2_Content()));
        m1.addLesson(createLesson(3L, 1L, 1L, m1.getTitle(), "Bài 3: Cấu trúc thư mục dự án Web tiêu chuẩn Maven/WAR",
                "18:45", 3, "Đã hoàn thành", true, "https://www.youtube.com/embed/dQw4w9WgXcQ",
                "Video hướng dẫn chi tiết (LMS Player)", "18:45", "ThS. Nguyễn Văn Expert", "Kiến trúc dự án",
                buildLesson1_3_Content()));

        // Module 2
        StudentModuleDTO m2 = createModule(2L, 1L, 2, "Làm chủ Java Servlet, Request & Response", 2);
        m2.addLesson(createLesson(4L, 2L, 1L, m2.getTitle(),
                "Bài 4: Vòng đời Servlet (Servlet Lifecycle: init, service, destroy)", "20:10", 4, "Đã hoàn thành",
                true, "https://www.youtube.com/embed/dQw4w9WgXcQ", "Phân tích vòng đời Servlet chi tiết", "20:10",
                "ThS. Nguyễn Văn Expert", "Servlet Core", buildLesson1_4_Content()));
        m2.addLesson(createLesson(5L, 2L, 1L, m2.getTitle(), "Bài 5: Xử lý HttpServletRequest và HttpServletResponse",
                "25:30", 5, "Đã hoàn thành", true, "https://www.youtube.com/embed/dQw4w9WgXcQ",
                "Làm việc với Request parameters, headers và Response", "25:30", "ThS. Nguyễn Văn Expert",
                "Servlet Core",
                buildRichLessonContent("Bài 5: Xử lý HttpServletRequest và HttpServletResponse",
                        "Servlet Request & Response",
                        "Servlet nhận thông tin từ Client thông qua HttpServletRequest và phản hồi về Client qua HttpServletResponse.")));
        m2.addLesson(createLesson(6L, 2L, 1L, m2.getTitle(), "Bài 6: Quản lý trạng thái với HttpSession và Cookie",
                "30:00", 6, "Đang học", false, "https://www.youtube.com/embed/dQw4w9WgXcQ",
                "Session & Cookie Management trong Java Web", "30:00", "ThS. Nguyễn Văn Expert", "Session & Auth",
                buildRichLessonContent("Bài 6: Quản lý trạng thái với HttpSession và Cookie", "HttpSession & Cookie",
                        "HttpSession lưu trữ dữ liệu phía Server, trong khi Cookie lưu trữ phía Client để duy trì phiên làm việc của người dùng.")));

        // Module 3
        StudentModuleDTO m3 = createModule(3L, 1L, 3, "JSP, JSTL và Kiến trúc MVC chuẩn mẫu", 3);
        m3.addLesson(createLesson(7L, 3L, 1L, m3.getTitle(), "Bài 7: Giới thiệu JSP Scriptlet, Expression và Directive",
                "18:00", 7, "Chưa bắt đầu", false, "", "JSP cơ bản", "18:00", "ThS. Nguyễn Văn Expert", "JSP & JSTL",
                buildRichLessonContent("Bài 7: Giới thiệu JSP Scriptlet, Expression và Directive", "JSP Basics",
                        "JavaServer Pages (JSP) giúp tạo trang web động bằng cách nhúng mã Java vào HTML thông qua Directive, Expression và Scriptlet.")));
        m3.addLesson(createLesson(8L, 3L, 1L, m3.getTitle(),
                "Bài 8: Sử dụng JSTL Core Tags và Expression Language (EL)", "24:15", 8, "Chưa bắt đầu", false, "",
                "JSTL Core Tags & EL", "24:15", "ThS. Nguyễn Văn Expert", "JSP & JSTL",
                buildRichLessonContent("Bài 8: Sử dụng JSTL Core Tags và Expression Language (EL)", "JSTL & EL",
                        "JSTL giúp loại bỏ mã Java thuần trong JSP, kết hợp EL để hiển thị dữ liệu sạch sẽ và an toàn.")));
        m3.addLesson(createLesson(9L, 3L, 1L, m3.getTitle(),
                "Bài 9: Xây dựng luồng MVC hoàn chỉnh: Servlet Controller + JSP View", "35:00", 9, "Chưa bắt đầu",
                false, "", "Kiến trúc MVC thực chiến", "35:00", "ThS. Nguyễn Văn Expert", "MVC Pattern",
                buildRichLessonContent("Bài 9: Xây dựng luồng MVC hoàn chỉnh", "MVC Architecture",
                        "Mô hình MVC phân tách rõ ràng trách nhiệm: Servlet đóng vai trò Controller tiếp nhận request, nạp Model và forward dữ liệu sang JSP View.")));

        // Module 4
        StudentModuleDTO m4 = createModule(4L, 1L, 4, "Kết nối PostgreSQL & Triển khai dự án thực tế", 4);
        m4.addLesson(createLesson(10L, 4L, 1L, m4.getTitle(),
                "Bài 10: Kết nối PostgreSQL qua JDBC và triển khai DAO Pattern", "28:00", 10, "Chưa bắt đầu", false, "",
                "JDBC & DAO Pattern", "28:00", "ThS. Nguyễn Văn Expert", "Database & DAO",
                buildRichLessonContent("Bài 10: Kết nối PostgreSQL qua JDBC và triển khai DAO Pattern", "JDBC & DAO",
                        "DAO (Data Access Object) trừu tượng hóa các thao tác truy vấn cơ sở dữ liệu PostgreSQL qua kết nối JDBC.")));
        m4.addLesson(createLesson(11L, 4L, 1L, m4.getTitle(),
                "Bài 11: Xử lý Transaction, Connection Pool và Bảo mật SQL Injection", "32:00", 11, "Chưa bắt đầu",
                false, "", "Database Security", "32:00", "ThS. Nguyễn Văn Expert", "Bảo mật",
                buildRichLessonContent("Bài 11: Xử lý Transaction và Connection Pool", "Transaction & Connection Pool",
                        "Sử dụng HikariCP Connection Pool và PreparedStatement để ngăn chặn tấn công SQL Injection.")));
        m4.addLesson(createLesson(12L, 4L, 1L, m4.getTitle(), "Bài 12: Đóng gói file WAR và Deploy lên Server thực tế",
                "20:00", 12, "Chưa bắt đầu", false, "", "Deploy & Production", "20:00", "ThS. Nguyễn Văn Expert",
                "Deployment", buildRichLessonContent("Bài 12: Đóng gói file WAR và Deploy lên Server", "WAR Deployment",
                        "Đóng gói ứng dụng Maven thành tập tin `.war` và triển khai trên Tomcat Server thực tế.")));

        c.modules.add(m1);
        c.modules.add(m2);
        c.modules.add(m3);
        c.modules.add(m4);
        COURSE_STORE.put(1L, c);
    }

    private static void initCourse2() {
        CourseDataHolder c = new CourseDataHolder();
        c.courseId = 2L;
        c.courseTitle = "Java Core từ cơ bản đến nâng cao";
        c.categoryName = "Lập trình";
        c.categoryTag = "Java Fundamental";

        StudentModuleDTO m1 = createModule(101L, 2L, 1, "Nền tảng Java & Lập trình Hướng đối tượng", 1);
        m1.addLesson(createLesson(101L, 101L, 2L, m1.getTitle(),
                "Bài 1: Giới thiệu Java 17 & Cấu trúc chương trình Java", "18:00", 1, "Đã hoàn thành", true,
                "https://www.youtube.com/embed/dQw4w9WgXcQ", "Java 17 Overview", "18:00", "Trần Minh Đức", "Java Basic",
                buildRichLessonContent("Bài 1: Giới thiệu Java 17 & Cấu trúc chương trình Java", "Java 17 Architecture",
                        "Tìm hiểu về JVM (Java Virtual Machine), JRE và JDK 17 LTS.")));
        m1.addLesson(createLesson(102L, 101L, 2L, m1.getTitle(),
                "Bài 2: Kiểu dữ liệu, Biến và Các phép toán trong Java", "20:30", 2, "Đã hoàn thành", true,
                "https://www.youtube.com/embed/dQw4w9WgXcQ", "Java Variables", "20:30", "Trần Minh Đức", "Java Basic",
                buildRichLessonContent("Bài 2: Kiểu dữ liệu, Biến và Các phép toán trong Java", "Primitive Data Types",
                        "Phân biệt kiểu dữ liệu nguyên thủy (Primitive) và kiểu dữ liệu tham chiếu (Reference).")));
        m1.addLesson(createLesson(103L, 101L, 2L, m1.getTitle(), "Bài 3: 4 Tính chất Hướng đối tượng OOP trong Java",
                "30:15", 3, "Đã hoàn thành", true, "https://www.youtube.com/embed/dQw4w9WgXcQ", "OOP Concepts", "30:15",
                "Trần Minh Đức", "OOP Core",
                buildRichLessonContent("Bài 3: 4 Tính chất Hướng đối tượng OOP trong Java", "4 Pillars of OOP",
                        "Đóng gói (Encapsulation), Kế thừa (Inheritance), Đa hình (Polymorphism) và Trừu tượng (Abstraction).")));

        StudentModuleDTO m2 = createModule(102L, 2L, 2, "Collections Framework & Generics", 2);
        m2.addLesson(createLesson(104L, 102L, 2L, m2.getTitle(), "Bài 4: Master ArrayList, LinkedList và Vector",
                "25:00", 4, "Đã hoàn thành", true, "https://www.youtube.com/embed/dQw4w9WgXcQ", "Java List Interface",
                "25:00", "Trần Minh Đức", "Collections",
                buildRichLessonContent("Bài 4: Master ArrayList, LinkedList và Vector", "Java List",
                        "So sánh hiệu năng giữa mảng động ArrayList và danh sách liên kết đôi LinkedList.")));
        m2.addLesson(createLesson(105L, 102L, 2L, m2.getTitle(),
                "Bài 5: Quản lý dữ liệu Key-Value với HashMap và TreeMap", "28:40", 5, "Đang học", false,
                "https://www.youtube.com/embed/dQw4w9WgXcQ", "Java Map Interface", "28:40", "Trần Minh Đức",
                "Collections",
                buildRichLessonContent("Bài 5: Quản lý dữ liệu Key-Value với HashMap và TreeMap", "HashMap & TreeMap",
                        "Cơ chế Hash Table trong HashMap và cấu trúc cây đỏ đen (Red-Black Tree) trong TreeMap.")));

        c.modules.add(m1);
        c.modules.add(m2);
        COURSE_STORE.put(2L, c);
    }

    private static void initCourse3() {
        CourseDataHolder c = new CourseDataHolder();
        c.courseId = 3L;
        c.courseTitle = "Cơ sở dữ liệu PostgreSQL";
        c.categoryName = "Cơ sở dữ liệu";
        c.categoryTag = "Database Administration";

        StudentModuleDTO m1 = createModule(201L, 3L, 1, "Module 1: Tổng quan SQL & PostgreSQL", 1);
        m1.addLesson(createLesson(201L, 201L, 3L, m1.getTitle(), "Bài 1: Giới thiệu tổng quan PostgreSQL và pgAdmin 4",
                "15:00", 1, "Đang học", false, "https://www.youtube.com/embed/dQw4w9WgXcQ", "PostgreSQL Overview",
                "15:00", "Lê Hoàng Nam", "SQL Basic",
                buildRichPostgresContent("Bài 1: Giới thiệu tổng quan PostgreSQL và pgAdmin 4",
                        "PostgreSQL 16 Features",
                        "PostgreSQL là hệ quản trị cơ sở dữ liệu quan hệ mã nguồn mở mạnh mẽ nhất hiện nay.")));
        m1.addLesson(createLesson(202L, 201L, 3L, m1.getTitle(), "Bài 2: Cài đặt và cấu hình dự án PostgreSQL", "20:00",
                2, "Chưa bắt đầu", false, "", "Setup PostgreSQL", "20:00", "Lê Hoàng Nam", "SQL Basic",
                buildRichPostgresContent("Bài 2: Cài đặt và cấu hình dự án PostgreSQL", "PostgreSQL Installation",
                        "Hướng dẫn cài đặt PostgreSQL Server 16 và kết nối qua pgAdmin 4 hoặc psql CLI.")));
        m1.addLesson(createLesson(203L, 201L, 3L, m1.getTitle(),
                "Bài 3: Thiết kế Schema: Tables, Primary Key & Foreign Key", "25:00", 3, "Chưa bắt đầu", false, "",
                "Database Schema Design", "25:00", "Lê Hoàng Nam", "Data Modeling",
                buildRichPostgresContent("Bài 3: Thiết kế Schema: Tables, Primary Key & Foreign Key",
                        "Schema & Constraints",
                        "Tạo bảng dữ liệu chuẩn hóa 3NF với các ràng buộc khóa chính và khóa ngoại.")));

        StudentModuleDTO m2 = createModule(202L, 3L, 2, "Module 2: Truy vấn nâng cao & Index Optimization", 2);
        m2.addLesson(createLesson(204L, 202L, 3L, m2.getTitle(),
                "Bài 4: Các phép liên kết JOIN (INNER JOIN, LEFT JOIN)", "22:00", 4, "Chưa bắt đầu", false, "",
                "PostgreSQL JOINs", "22:00", "Lê Hoàng Nam", "SQL Advanced",
                buildRichPostgresContent("Bài 4: Các phép liên kết JOIN", "SQL JOIN Operations",
                        "Kết hợp dữ liệu từ nhiều bảng quan hệ với INNER JOIN, LEFT JOIN và FULL OUTER JOIN.")));

        c.modules.add(m1);
        c.modules.add(m2);
        COURSE_STORE.put(3L, c);
    }

    private static void initCourse4() {
        CourseDataHolder c = new CourseDataHolder();
        c.courseId = 4L;
        c.courseTitle = "HTML, CSS và Bootstrap thực chiến";
        c.categoryName = "Phát triển Web";
        c.categoryTag = "Frontend Design";

        StudentModuleDTO m1 = createModule(301L, 4L, 1, "Module 1: HTML5 & CSS3 căn bản", 1);
        m1.addLesson(createLesson(301L, 301L, 4L, m1.getTitle(), "Bài 1: Thẻ HTML5 Semantic & Bố cục trang Web",
                "16:00", 1, "Đã hoàn thành", true, "https://www.youtube.com/embed/dQw4w9WgXcQ", "HTML5 Semantic",
                "16:00", "Phạm Thu Hà", "HTML5", buildRichLessonContent("Bài 1: Thẻ HTML5 Semantic & Bố cục trang Web",
                        "HTML5 Structure", "Sử dụng header, nav, main, section, article, footer chuẩn SEO.")));
        m1.addLesson(createLesson(302L, 301L, 4L, m1.getTitle(), "Bài 2: Làm chủ CSS Flexbox và Grid Layout", "24:00",
                2, "Đã hoàn thành", true, "https://www.youtube.com/embed/dQw4w9WgXcQ", "CSS Flexbox & Grid", "24:00",
                "Phạm Thu Hà", "CSS3 Layout", buildRichLessonContent("Bài 2: Làm chủ CSS Flexbox và Grid Layout",
                        "Flexbox vs Grid", "Dàn trang responsive hiện đại không lo vỡ khung.")));

        c.modules.add(m1);
        COURSE_STORE.put(4L, c);
    }

    private static void initCourse5() {
        CourseDataHolder c = new CourseDataHolder();
        c.courseId = 5L;
        c.courseTitle = "JavaScript nền tảng";
        c.categoryName = "Lập trình";
        c.categoryTag = "Frontend JS";

        StudentModuleDTO m1 = createModule(401L, 5L, 1, "Module 1: Cú pháp JS & DOM Manipulation", 1);
        m1.addLesson(createLesson(401L, 401L, 5L, m1.getTitle(),
                "Bài 1: Khai báo Biến ES6 (let, const) và Kiểu dữ liệu", "18:00", 1, "Đã hoàn thành", true,
                "https://www.youtube.com/embed/dQw4w9WgXcQ", "JavaScript ES6", "18:00", "Nguyễn Minh Khoa",
                "JS Fundamentals", buildRichLessonContent("Bài 1: Khai báo Biến ES6 (let, const) và Kiểu dữ liệu",
                        "ES6 Variables", "Scope trong JavaScript: Block scope vs Function scope.")));
        m1.addLesson(createLesson(402L, 401L, 5L, m1.getTitle(),
                "Bài 2: Thao tác DOM API và Bắt sự kiện Event Listener", "25:00", 2, "Đã hoàn thành", true,
                "https://www.youtube.com/embed/dQw4w9WgXcQ", "DOM Manipulation", "25:00", "Nguyễn Minh Khoa", "DOM API",
                buildRichLessonContent("Bài 2: Thao tác DOM API và Bắt sự kiện Event Listener", "DOM Event Handling",
                        "Truy xuất và chỉnh sửa HTML elements bằng addEventListener.")));

        c.modules.add(m1);
        COURSE_STORE.put(5L, c);
    }

    /* ── Public API ── */

    public static synchronized LessonViewDTO getLessonView(Long courseId, Long requestedLessonId) {
        if (courseId == null) {
            courseId = 1L;
        }

        CourseDataHolder holder = COURSE_STORE.get(courseId);
        if (holder == null) {
            holder = createFallbackCourse(courseId);
            COURSE_STORE.put(courseId, holder);
        }

        LessonViewDTO viewDTO = new LessonViewDTO();
        viewDTO.setCourseId(holder.courseId);
        viewDTO.setCourseTitle(holder.courseTitle);
        viewDTO.setCategoryName(holder.categoryName);
        viewDTO.setCategoryTag(holder.categoryTag);

        List<StudentModuleDTO> modulesList = new ArrayList<>();
        List<StudentLessonDTO> flatLessons = new ArrayList<>();

        for (StudentModuleDTO m : holder.modules) {
            StudentModuleDTO copyM = new StudentModuleDTO();
            copyM.setModuleId(m.getModuleId());
            copyM.setCourseId(m.getCourseId());
            copyM.setModuleNumber(m.getModuleNumber());
            copyM.setTitle(m.getTitle());
            copyM.setOrderIndex(m.getOrderIndex());

            for (StudentLessonDTO l : m.getLessons()) {
                copyM.addLesson(l);
                flatLessons.add(l);
            }
            modulesList.add(copyM);
        }
        viewDTO.setModules(modulesList);

        StudentLessonDTO current = null;
        if (requestedLessonId != null) {
            for (StudentLessonDTO l : flatLessons) {
                if (l.getLessonId().equals(requestedLessonId)) {
                    current = l;
                    break;
                }
            }
        }

        if (current == null) {
            for (StudentLessonDTO l : flatLessons) {
                if (!l.isCompleted()) {
                    current = l;
                    break;
                }
            }
        }
        if (current == null && !flatLessons.isEmpty()) {
            current = flatLessons.get(0);
        }

        viewDTO.setCurrentLesson(current);

        if (current != null) {
            int currentIndex = -1;
            for (int i = 0; i < flatLessons.size(); i++) {
                if (flatLessons.get(i).getLessonId().equals(current.getLessonId())) {
                    currentIndex = i;
                    break;
                }
            }
            if (currentIndex > 0) {
                viewDTO.setPrevLesson(flatLessons.get(currentIndex - 1));
            } else {
                viewDTO.setPrevLesson(null);
            }

            if (currentIndex >= 0 && currentIndex < flatLessons.size() - 1) {
                viewDTO.setNextLesson(flatLessons.get(currentIndex + 1));
            } else {
                viewDTO.setNextLesson(null);
            }

            Long activeModuleId = current.getModuleId();
            for (StudentModuleDTO m : viewDTO.getModules()) {
                if (m.getModuleId().equals(activeModuleId)) {
                    m.setExpanded(true);
                }
            }
        }

        viewDTO.recalculateProgress();
        return viewDTO;
    }

    public static synchronized boolean toggleLessonComplete(Long courseId, Long lessonId) {
        if (courseId == null)
            courseId = 1L;
        CourseDataHolder holder = COURSE_STORE.get(courseId);
        if (holder == null)
            return false;

        for (StudentModuleDTO m : holder.modules) {
            for (StudentLessonDTO l : m.getLessons()) {
                if (l.getLessonId().equals(lessonId)) {
                    boolean newStatus = !l.isCompleted();
                    l.setCompleted(newStatus);
                    l.setStatus(newStatus ? "Đã hoàn thành" : "Đang học");
                    m.recalculateStats();
                    return newStatus;
                }
            }
        }
        return false;
    }

    /* ── Helper Factories ── */

    private static StudentModuleDTO createModule(Long id, Long crsId, Integer num, String title, Integer ord) {
        StudentModuleDTO m = new StudentModuleDTO();
        m.setModuleId(id);
        m.setCourseId(crsId);
        m.setModuleNumber(num);
        m.setTitle(title);
        m.setOrderIndex(ord);
        return m;
    }

    private static StudentLessonDTO createLesson(Long id, Long modId, Long crsId, String modTitle,
            String title, String dur, Integer ord,
            String status, boolean comp, String vUrl,
            String vTitle, String vDur, String exp, String cat,
            String html) {
        StudentLessonDTO dto = new StudentLessonDTO();
        dto.setLessonId(id);
        dto.setModuleId(modId);
        dto.setCourseId(crsId);
        dto.setModuleTitle(modTitle);
        dto.setTitle(title);
        dto.setDuration(dur);
        dto.setOrderIndex(ord);
        dto.setStatus(status);
        dto.setCompleted(comp);
        dto.setVideoUrl(vUrl);
        dto.setVideoTitle(vTitle);
        dto.setVideoDuration(vDur);
        dto.setExpertName(exp);
        dto.setCategoryTag(cat);
        dto.setContentHtml(html);
        return dto;
    }

    private static CourseDataHolder createFallbackCourse(Long courseId) {
        CourseDataHolder c = new CourseDataHolder();
        c.courseId = courseId;
        c.courseTitle = "Khóa học #" + courseId;
        c.categoryName = "Chuyên đề lập trình";
        c.categoryTag = "Lập trình nâng cao";

        StudentModuleDTO m = createModule(1000L + courseId, courseId, 1, "Module 1: Kiến thức nền tảng", 1);
        m.setExpanded(true);

        m.addLesson(createLesson(1L, m.getModuleId(), courseId, m.getTitle(), "Bài 1: Giới thiệu tổng quan khóa học",
                "15:00", 1, "Đang học", false, "https://www.youtube.com/embed/dQw4w9WgXcQ", "Video bài giảng", "15:00",
                "ThS. Nguyễn Văn Expert", "Nền tảng", buildRichLessonContent("Bài 1: Giới thiệu tổng quan khóa học",
                        "Tổng quan", "Chào mừng học viên đến với bài học đầu tiên trong khóa học.")));
        m.addLesson(createLesson(2L, m.getModuleId(), courseId, m.getTitle(), "Bài 2: Cài đặt và cấu hình dự án",
                "20:00", 2, "Chưa bắt đầu", false, "", "Cấu hình dự án", "20:00", "ThS. Nguyễn Văn Expert", "Thực hành",
                buildRichLessonContent("Bài 2: Cài đặt và cấu hình dự án", "Cấu hình",
                        "Hướng dẫn các bước cài đặt phần mềm và công cụ thực hành.")));

        c.modules.add(m);
        return c;
    }

    /* ── Content Generators ── */

    private static String buildLesson1_1_Content() {
        return """
                <div class="lesson-rich-content">
                    <section class="lesson-section mb-4">
                        <h2 class="lesson-heading-1">1. Kiến trúc Client - Server và Giao thức HTTP</h2>
                        <p class="lesson-paragraph">
                            Mô hình Web hoạt động dựa trên cơ chế Request - Response giữa Client (Trình duyệt) và Server (Máy chủ Web). Giao thức HTTP (HyperText Transfer Protocol) là chuẩn truyền tải thông tin không lưu trạng thái (Stateless).
                        </p>
                        <ul>
                            <li><strong>HTTP Methods:</strong> GET (lấy dữ liệu), POST (gửi dữ liệu), PUT, DELETE...</li>
                            <li><strong>HTTP Status Codes:</strong> 200 OK, 302 Redirect, 404 Not Found, 500 Internal Server Error.</li>
                            <li><strong>Web Container (Tomcat):</strong> Môi trường thực thi Java Servlet và JSP, tiếp nhận socket và chuyển đổi thành đối tượng Java.</li>
                        </ul>
                    </section>
                </div>
                """;
    }

    private static String buildLesson1_2_Content() {
        return """
                <div class="lesson-rich-content">
                    <section class="lesson-section mb-4">
                        <h2 class="lesson-heading-1">1. Cài đặt Môi trường Phát triển</h2>
                        <p class="lesson-paragraph">
                            Để bắt đầu phát triển ứng dụng Java Web hiện đại, chúng ta cần các công cụ:
                        </p>
                        <ul>
                            <li><strong>JDK 17 LTS:</strong> Phiên bản Java chuẩn hỗ trợ Jakarta EE 10.</li>
                            <li><strong>Apache Tomcat 10+:</strong> Web Container hỗ trợ namespace <code>jakarta.*</code>.</li>
                            <li><strong>Maven 3.8+:</strong> Công cụ quản lý phụ thuộc và đóng gói ứng dụng.</li>
                        </ul>
                    </section>
                </div>
                """;
    }

    private static String buildLesson1_3_Content() {
        return """
                                <div class="lesson-rich-content">
                                    <section class="lesson-section mb-4">
                                        <h2 class="lesson-heading-1">1. Tổng quan cấu trúc thư mục Web Application (WAR)</h2>
                                        <p class="lesson-paragraph">
                                            Trong kiến trúc Java Servlet & JSP, một ứng dụng Web (Web Application Archive - WAR) phải tuân thủ nghiêm ngặt quy định về cấu trúc thư mục do đặc tả của <strong>Jakarta EE / Java EE</strong> quy định. Điều này đảm bảo rằng bất kỳ Servlet Container nào như Apache Tomcat, Jetty hay WildFly cũng có thể đọc và nạp ứng dụng một cách chính xác.
                                        </p>

                                        <div class="lesson-code-card mb-4">
                                            <div class="lesson-code-header">
                                                <span class="d-flex align-items-center gap-2">
                                                    <i class="bi bi-folder2-open text-primary"></i>
                                                    <strong>Cấu trúc thư mục tiêu chuẩn Maven (Standard Directory Layout):</strong>
                                                </span>
                                                <button class="btn btn-sm btn-outline-secondary copy-btn" onclick="copyCode(this)" title="Sao chép">
                                                    <i class="bi bi-clipboard"></i> Copy
                                                </button>
                                            </div>
                                            <pre class="lesson-code-body"><code>my-java-web-app/
                ├── pom.xml                                   # File cấu hình Maven, dependencies: servlet-api, jstl, postgresql ...
                └── src/
                    └── main/
                        ├── java/                             # Chứa mã nguồn Java: Controllers, Models, DAO, Service ...
                        │   └── com/lms/web/
                        │       ├── controller/               # Các lớp HttpServlet xử lý request ...
                        │       ├── model/                    # Java Bean / Entity đại diện dữ liệu ...
                        │       └── dao/                      # Tầng giao tiếp cơ sở dữ liệu PostgreSQL ...
                        ├── resources/                        # File cấu hình db.properties, logback.xml ...
                        └── webapp/                           # Gốc tài nguyên web (Context Root) ...
                            ├── index.jsp                     # Trang chủ hoặc trang chào mừng công khai ...
                            ├── assets/                       # Tài nguyên tĩnh công khai (CSS, JS, Images, Bootstrap ...)
                            │   ├── css/
                            │   ├── js/
                            │   └── images/
                            └── WEB-INF/                      # <!-- THƯ MỤC BẢO MẬT: Client KHÔNG THỂ truy cập trực tiếp -->
                                ├── web.xml                   # Deployment Descriptor (nếu không dùng Servlet Annotation) ...
                                ├── lib/                      # Các file thư viện JAR bên ngoài (khi deploy) ...
                                └── views/                    # Nơi lưu trữ JSP riêng tư, bảo vệ tránh truy cập URL trực tiếp ...
                                    ├── home.jsp
                                    ├── course-detail.jsp
                                    └── lesson-view.jsp</code></pre>
                                        </div>
                                    </section>

                                    <section class="lesson-section mb-4">
                                        <h2 class="lesson-heading-1">2. Tầm quan trọng của thư mục <span class="text-danger">WEB-INF/</span></h2>
                                        <p class="lesson-paragraph">
                                            Thư mục <code class="inline-code text-danger fw-bold">WEB-INF/</code> là một trong những cơ chế bảo mật cốt lõi của Java Web. Trình duyệt người dùng (Client) <strong>hoàn toàn không thể</strong> gửi request URL trực tiếp để tải về bất kỳ tập tin nào nằm trong <code class="inline-code text-danger">WEB-INF/</code> (kết quả sẽ trả về lỗi HTTP 404 Not Found).
                                        </p>

                                        <div class="lesson-alert-card mb-3">
                                            <div class="alert-icon text-primary"><i class="bi bi-shield-check fs-4"></i></div>
                                            <div class="alert-content">
                                                <strong>Bảo vệ mã nguồn JSP:</strong> Đặt file JSP trong thư mục <code class="inline-code">WEB-INF/views/</code> ngăn học viên hoặc người dùng bên ngoài bypass (vượt mặt) Servlet Controller. Mọi truy cập vào hệ thống bắt buộc phải đi qua Servlet để kiểm tra quyền và nạp dữ liệu từ Database.
                                            </div>
                                        </div>

                                        <div class="lesson-alert-card mb-4">
                                            <div class="alert-icon text-success"><i class="bi bi-arrow-left-right fs-4"></i></div>
                                            <div class="alert-content">
                                                <strong>Cơ chế RequestDispatcher Forward:</strong> Chỉ có Servlet chạy trên máy chủ mới được phép sử dụng cú pháp <code class="inline-code text-primary">request.getRequestDispatcher("/WEB-INF/views/lesson-view.jsp").forward(request, response)</code> để hiển thị giao diện cho người dùng.
                                            </div>
                                        </div>
                                    </section>

                                    <section class="lesson-section mb-4">
                                        <h2 class="lesson-heading-1">3. Cấu hình Maven căn bản (<code class="text-primary">pom.xml</code>) cho Web Application</h2>
                                        <p class="lesson-paragraph">
                                            File <code class="inline-code text-primary">pom.xml</code> đóng vai trò điều phối quản lý thư viện và chỉ thị build đóng gói thành file <code class="inline-code">war</code>:
                                        </p>

                                        <div class="lesson-code-card mb-4">
                                            <div class="lesson-code-header">
                                                <span class="d-flex align-items-center gap-2">
                                                    <i class="bi bi-filetype-xml text-warning"></i>
                                                    <strong>pom.xml</strong>
                                                </span>
                                                <button class="btn btn-sm btn-outline-secondary copy-btn" onclick="copyCode(this)" title="Sao chép">
                                                    <i class="bi bi-clipboard"></i> Copy
                                                </button>
                                            </div>
                                            <pre class="lesson-code-body"><code>&lt;project xmlns="http://maven.apache.org/POM/4.0.0" ...&gt;
                    &lt;modelVersion&gt;4.0.0&lt;/modelVersion&gt;
                    &lt;groupId&gt;com.lms.web&lt;/groupId&gt;
                    &lt;artifactId&gt;java-servlet-mvc&lt;/artifactId&gt;
                    &lt;packaging&gt;war&lt;/packaging&gt;
                    &lt;version&gt;1.0.0&lt;/version&gt;

                    &lt;dependencies&gt;
                        &lt;!-- Jakarta Servlet API 6.0+ (Apache Tomcat 10+) --&gt;
                        &lt;dependency&gt;
                            &lt;groupId&gt;jakarta.servlet&lt;/groupId&gt;
                            &lt;artifactId&gt;jakarta.servlet-api&lt;/artifactId&gt;
                            &lt;version&gt;6.0.0&lt;/version&gt;
                            &lt;scope&gt;provided&lt;/scope&gt;
                        &lt;/dependency&gt;
                    &lt;/dependencies&gt;
                &lt;/project&gt;</code></pre>
                                        </div>
                                    </section>
                                </div>
                                """;
    }

    private static String buildLesson1_4_Content() {
        return """
                <div class="lesson-rich-content">
                    <section class="lesson-section mb-4">
                        <h2 class="lesson-heading-1">1. Vòng đời của Servlet (Servlet Lifecycle)</h2>
                        <p class="lesson-paragraph">
                            Một HttpServlet được Servlet Container quản lý thông qua 3 giai đoạn cốt lõi:
                        </p>
                        <ol>
                            <li><strong>Khởi tạo (<code>init()</code>):</strong> Được gọi đúng một lần khi Servlet được nạp vào bộ nhớ.</li>
                            <li><strong>Phục vụ (<code>service()</code>):</strong> Tiếp nhận request từ Client và điều hướng sang <code>doGet()</code>, <code>doPost()</code> tương ứng.</li>
                            <li><strong>Hủy (<code>destroy()</code>):</strong> Giải phóng tài nguyên trước khi Server tắt hoặc reload context.</li>
                        </ol>
                    </section>
                </div>
                """;
    }

    private static String buildRichLessonContent(String title, String topic, String summary) {
        return """
                                <div class="lesson-rich-content">
                                    <section class="lesson-section mb-4">
                                        <h2 class="lesson-heading-1">1. Tổng quan bài học: %s</h2>
                                        <p class="lesson-paragraph">
                                            %s
                                        </p>
                                        <p class="lesson-paragraph">
                                            Trong thực tế phát triển phần mềm chuyên nghiệp, việc nắm vững <strong>%s</strong> là chìa khóa để viết mã nguồn tối ưu, dễ bảo trì và mở rộng sau này.
                                        </p>

                                        <div class="lesson-code-card mb-4">
                                            <div class="lesson-code-header">
                                                <span class="d-flex align-items-center gap-2">
                                                    <i class="bi bi-file-earmark-code text-primary"></i>
                                                    <strong>Mã nguồn minh họa (%s):</strong>
                                                </span>
                                                <button class="btn btn-sm btn-outline-secondary copy-btn" onclick="copyCode(this)" title="Sao chép">
                                                    <i class="bi bi-clipboard"></i> Copy
                                                </button>
                                            </div>
                                            <pre class="lesson-code-body"><code>// Thực hành bài học: %s
                package com.lms.demo;

                public class DemoProcessor {
                    public static void main(String[] args) {
                        System.out.println("=== Thực thi bài học: %s ===");

                        // Gọi hàm xử lý chính
                        processData("%s");
                    }

                    public static void processData(String input) {
                        if (input != null && !input.isEmpty()) {
                            System.out.println("[OK] Đã xử lý dữ liệu chủ đề: " + input);
                        }
                    }
                }</code></pre>
                                        </div>
                                    </section>

                                    <section class="lesson-section mb-4">
                                        <h2 class="lesson-heading-1">2. Lưu ý và Thực hành</h2>
                                        <div class="lesson-alert-card mb-3">
                                            <div class="alert-icon text-primary"><i class="bi bi-lightbulb fs-4"></i></div>
                                            <div class="alert-content">
                                                <strong>Kiến thức trọng tâm:</strong> Học viên nên chạy thử mã nguồn ví dụ trên môi trường IDE (IntelliJ / Eclipse), thử nghiệm chỉnh sửa biến đầu vào để hiểu rõ luồng chạy.
                                            </div>
                                        </div>
                                        <div class="lesson-alert-card mb-3">
                                            <div class="alert-icon text-success"><i class="bi bi-check2-square fs-4"></i></div>
                                            <div class="alert-content">
                                                <strong>Yêu cầu hoàn thành:</strong> Đảm bảo hiểu rõ bản chất lý thuyết trước khi bấm nút "Đánh dấu hoàn thành" để hệ thống tính tiến độ bài học.
                                            </div>
                                        </div>
                                    </section>
                                </div>
                                """
                .formatted(title, summary, topic, topic, title, title, topic);
    }

    private static String buildRichPostgresContent(String title, String topic, String summary) {
        return """
                                <div class="lesson-rich-content">
                                    <section class="lesson-section mb-4">
                                        <h2 class="lesson-heading-1">1. Kiến thức cốt lõi: %s</h2>
                                        <p class="lesson-paragraph">
                                            %s
                                        </p>

                                        <div class="lesson-code-card mb-4">
                                            <div class="lesson-code-header">
                                                <span class="d-flex align-items-center gap-2">
                                                    <i class="bi bi-database text-info"></i>
                                                    <strong>Câu lệnh SQL mẫu (%s):</strong>
                                                </span>
                                                <button class="btn btn-sm btn-outline-secondary copy-btn" onclick="copyCode(this)" title="Sao chép">
                                                    <i class="bi bi-clipboard"></i> Copy
                                                </button>
                                            </div>
                                            <pre class="lesson-code-body"><code>-- PostgreSQL Script: %s
                CREATE TABLE IF NOT EXISTS courses (
                    course_id BIGSERIAL PRIMARY KEY,
                    title VARCHAR(255) NOT NULL,
                    category_name VARCHAR(100),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );

                -- Truy vấn mẫu
                SELECT course_id, title, category_name
                FROM courses
                WHERE category_name IS NOT NULL
                ORDER BY created_at DESC;</code></pre>
                                        </div>
                                    </section>
                                </div>
                                """
                .formatted(title, summary, topic, title);
    }

    /* ── Inner Data Class ── */
    private static class CourseDataHolder {
        Long courseId;
        String courseTitle;
        String categoryName;
        String categoryTag;
        List<StudentModuleDTO> modules = new ArrayList<>();
    }
}
