# Student Dashboard và Lesson View — Code Flow Guide

Tài liệu này tổng hợp và giải thích chi tiết, có hệ thống toàn bộ luồng hoạt động thực tế của hai chức năng **Student Dashboard** và **Lesson View** trong hệ thống LMS (Java Servlet 6.0, JSP, JavaScript, PostgreSQL, Maven). Tất cả đường dẫn file trong tài liệu đều sử dụng link tương đối, có thể nhấp trực tiếp để mở mã nguồn trong workspace.

---

## 1. Tổng quan

Kiến trúc thực tế đang vận hành trong dự án là mô hình MVC truyền thống trên nền Jakarta Servlet & JSP:
- **Tầng Frontend (FE):** Giao diện được dựng bằng JSP kết hợp JSTL/EL, Bootstrap 5. JavaScript chạy tại trình duyệt đảm nhận các tương tác thời gian thực (phân trang client-side, lọc dữ liệu trên DOM, gửi AJAX).
- **Tầng Backend (BE):** Request đi qua chuỗi Filter ([EncodingFilter.java](src/main/java/com/lms/filter/EncodingFilter.java), [AuthFilter.java](src/main/java/com/lms/filter/AuthFilter.java)), sau đó được tiếp nhận bởi Servlet kế thừa từ [BaseServlet.java](src/main/java/com/lms/controller/BaseServlet.java). Servlet kiểm tra session, quyền hạn, tiếp nhận tham số và điều phối xử lý.
- **Tầng Dữ liệu:**
  - **Student Dashboard:** Gọi trực tiếp xuống cơ sở dữ liệu PostgreSQL thông qua [StudentDashboardDAO.java](src/main/java/com/lms/dao/StudentDashboardDAO.java) bằng JDBC PreparedStatement (không qua tầng Service trung gian).
  - **Lesson View:** Không kết nối PostgreSQL mà lấy và lưu trữ dữ liệu mô phỏng trong bộ nhớ RAM (In-memory Store) thông qua lớp [MockLessonData.java](src/main/java/com/lms/mock/MockLessonData.java).

---

## 2. Student Dashboard

### 2.1. Các file liên quan

| File | Vai trò trong luồng |
| :--- | :--- |
| [EncodingFilter.java](src/main/java/com/lms/filter/EncodingFilter.java) | Filter toàn cục (`/*`), thiết lập UTF-8 cho request/response |
| [AuthFilter.java](src/main/java/com/lms/filter/AuthFilter.java) | Filter chặn truy cập trái phép vào `/student/*`, kiểm tra đăng nhập (`authUser`) và status `ACTIVE` |
| [BaseServlet.java](src/main/java/com/lms/controller/BaseServlet.java) | Class cha cung cấp `authorize()`, `getCurrentUser()` và `render()` |
| [StudentHomeServlet.java](src/main/java/com/lms/controller/StudentHomeServlet.java) | Servlet tiếp nhận `/student/home` & `/student/dashboard`, gọi DAO và nạp dữ liệu vào request |
| [StudentDashboardDAO.java](src/main/java/com/lms/dao/StudentDashboardDAO.java) | DAO thực thi 5 câu lệnh SQL truy vấn PostgreSQL lấy khóa học và số liệu thống kê |
| [DBContext.java](src/main/java/com/lms/dao/DBContext.java) | Lớp trừu tượng cung cấp kết nối JDBC thông qua [ConnectionManager.java](src/main/java/com/lms/util/ConnectionManager.java) |
| [User.java](src/main/java/com/lms/model/User.java) | Model chứa thông tin người dùng trong session (`userId`, `fullName`, `role`) |
| [Course.java](src/main/java/com/lms/model/Course.java) | Model chứa thông tin khóa học (`title`, `categoryName`, `instructorName`, `progress`, v.v.) |
| [home.jsp](src/main/webapp/WEB-INF/views/student/home.jsp) | Giao diện JSP của Dashboard hiển thị Welcome card, 4 thẻ thống kê và 2 danh sách khóa học |
| [header.jsp](src/main/webapp/WEB-INF/views/common/header.jsp) | Navbar dùng chung, hiển thị tên học viên và điều hướng |
| [footer.jsp](src/main/webapp/WEB-INF/views/common/footer.jsp) | Chân trang dùng chung |
| [student-home.css](src/main/webapp/assets/css/student-home.css) | Định kiểu giao diện cho thẻ thống kê, card khóa học và thanh tiến độ |
| [student-home.js](src/main/webapp/assets/js/student-home.js) | Script client-side xử lý phân trang và tìm kiếm/lọc khóa học đề xuất trên DOM |
| [learningmanagement.sql](learningmanagement.sql) | File schema PostgreSQL định nghĩa các bảng liên quan |

---

### 2.2. Luồng hoạt động tổng thể

1. Người dùng gửi yêu cầu HTTP GET tới URL `/student/home` (hoặc `/student/dashboard`).
2. [EncodingFilter.java](src/main/java/com/lms/filter/EncodingFilter.java) đặt mã hóa `UTF-8`.
3. [AuthFilter.java](src/main/java/com/lms/filter/AuthFilter.java) nhận diện đường dẫn thuộc nhóm được bảo vệ (`/student/*`), lấy đối tượng `authUser` từ `HttpSession`. Nếu chưa đăng nhập hoặc status khác `ACTIVE`, chuyển hướng về `/login`.
4. [StudentHomeServlet.java](src/main/java/com/lms/controller/StudentHomeServlet.java) tiếp nhận request trong phương thức `doGet()`.
5. Phương thức `authorize(request, response, "STUDENT")` trong [BaseServlet.java](src/main/java/com/lms/controller/BaseServlet.java) xác thực role của user. Nếu không phải `STUDENT`, trả về mã lỗi `403 Forbidden`.
6. Servlet lấy `currentUserId` từ session và gọi `dashboardDAO.loadDashboard(currentUserId)` trong [StudentDashboardDAO.java](src/main/java/com/lms/dao/StudentDashboardDAO.java). (Nếu có `SQLException`, bắt lỗi, set cờ `dashboardError = true`).
7. [StudentDashboardDAO.java](src/main/java/com/lms/dao/StudentDashboardDAO.java) mở kết nối JDBC tới PostgreSQL, thực thi 5 truy vấn SQL và trả về đối tượng `DashboardData`.
8. Servlet đưa 8 biến vào `request.setAttribute()`: `studentName`, `learningCourses`, `recommendedCourses`, `learningCourseCount`, `completedCourseCount`, `completedLessonCount`, `completedLessonsThisWeek`, `passedQuizCount`.
9. Servlet gọi `render(request, response, "student/home")` trong [BaseServlet.java](src/main/java/com/lms/controller/BaseServlet.java) để forward request sang [home.jsp](src/main/webapp/WEB-INF/views/student/home.jsp).
10. [home.jsp](src/main/webapp/WEB-INF/views/student/home.jsp) render mã HTML trả về trình duyệt.
11. Trình duyệt tải [student-home.js](src/main/webapp/assets/js/student-home.js), kích hoạt phân trang (3 card/trang) và bộ lọc trên giao diện.

---

### 2.3. FE — JSP, JavaScript và CSS

- **Nhận và hiển thị dữ liệu:** [home.jsp](src/main/webapp/WEB-INF/views/student/home.jsp) sử dụng JSTL/EL để hiển thị:
  - `${dashboardError}`: Hiển thị cảnh báo nếu lỗi tải dữ liệu từ database.
  - `<c:out value="${studentName}" />`: Tên học viên trên Welcome card.
  - 4 chỉ số thống kê: `${learningCourseCount}`, `${completedCourseCount}`, `${completedLessonCount}`, `${passedQuizCount}`.
  - Vòng lặp `<c:forEach var="course" items="${recommendedCourses}">`: Hiển thị danh sách khóa học đề xuất kèm danh mục, giảng viên, số bài học (`${course.lessonCount}`) và số học viên (`${course.studentCount}`).
  - Vòng lặp `<c:forEach var="course" items="${learningCourses}">`: Hiển thị các khóa đang theo học kèm thanh tiến độ `${course.progress}%` và số bài đã học `${course.completedLessons}/${course.totalLessons}`.
- **Định dạng giao diện:** [student-home.css](src/main/webapp/assets/css/student-home.css) quản lý màu sắc, tỷ lệ thẻ card và thanh progress bar.
- **Tương tác Client-side trong [student-home.js](src/main/webapp/assets/js/student-home.js):**
  - Hàm `initLearningPagination()`: Đếm các thẻ trong `#learningCoursesList`, chia trang theo hằng số `COURSES_PER_PAGE = 3` và ẩn/hiện thẻ khi bấm nút chuyển trang.
  - Hàm `initRecommendedCourses()`: Đọc các thuộc tính `data-category` và `data-instructor` từ các thẻ card đã render để tự động tạo thẻ `<option>` cho hai dropdown lọc danh mục và giảng viên; đồng thời lắng nghe ô tìm kiếm `#recommendedKeyword` để lọc trực tiếp trên DOM.
- **Liên kết và chuyển hướng thực tế trên giao diện:**
  - Nút *"Khám phá khóa học"*: nhảy nội bộ tới `#recommended-courses`.
  - Nút *"Xem khóa học"* trên thẻ khóa học đề xuất và đang học: trỏ tới `${pageContext.request.contextPath}/courses/detail?id=${course.courseId}`.

---

### 2.4. BE — Servlet, Service, DAO và Model/DTO

- **Xác thực quyền hạn trong [BaseServlet.java](src/main/java/com/lms/controller/BaseServlet.java):**
  ```java
  protected boolean authorize(HttpServletRequest request, HttpServletResponse response, String... allowedRoles) throws IOException {
      if (!authorize(request, response)) return false;
      User currentUser = getCurrentUser(request);
      String currentRole = currentUser.getRole();
      for (String allowedRole : allowedRoles) {
          if (allowedRole != null && allowedRole.equalsIgnoreCase(currentRole)) return true;
      }
      response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập!");
      return false;
  }
  ```
- **Xử lý chính trong [StudentHomeServlet.java](src/main/java/com/lms/controller/StudentHomeServlet.java):**
  Phương thức `doGet()` tiếp nhận request, lấy thông tin user từ session:
  ```java
  User currentUser = getCurrentUser(request);
  DashboardData dashboardData;
  try {
      dashboardData = dashboardDAO.loadDashboard(currentUser.getUserId());
  } catch (SQLException exception) {
      LOGGER.log(Level.SEVERE, "Could not load the student dashboard.", exception);
      dashboardData = DashboardData.empty();
      request.setAttribute("dashboardError", true);
  }
  request.setAttribute("studentName", currentUser.getFullName());
  request.setAttribute("learningCourses", dashboardData.learningCourses());
  request.setAttribute("recommendedCourses", dashboardData.recommendedCourses());
  // ... nạp các biến thống kê ...
  render(request, response, "student/home");
  ```
  *(Lưu ý: Không có tầng Service trung gian, Servlet gọi trực tiếp DAO).*
- **Đối tượng dữ liệu:**
  - [User.java](src/main/java/com/lms/model/User.java): Chứa thông tin tài khoản đăng nhập.
  - [Course.java](src/main/java/com/lms/model/Course.java): Chứa thông tin chi tiết từng khóa học.
  - `StudentDashboardDAO.DashboardData`: Java Record lưu trữ kết quả thống kê gồm danh sách khóa học và các con số KPIs.

---

### 2.5. Database

Trong [StudentDashboardDAO.java](src/main/java/com/lms/dao/StudentDashboardDAO.java), phương thức `loadDashboard(long studentId)` mở một `Connection` duy nhất thông qua [DBContext.java](src/main/java/com/lms/dao/DBContext.java) và thực thi 5 truy vấn SQL:

1. **Lấy danh sách khóa học đang theo học (`loadLearningCourses`):**
   - **Bảng truy cập:** `registration`, `course`, `setting`, `"user"`, `lesson`, `lesson_progress` (được định nghĩa tại [learningmanagement.sql](learningmanagement.sql)).
   - **Mục đích:** Lấy các khóa học có `registration.status = 'ACTIVE'` của học viên (`registration.user_id = ?`). Sử dụng subquery gộp `lesson` và `lesson_progress` để tính tổng số bài (`total_lessons`), số bài hoàn thành (`completed_lessons`) và tính toán tỷ lệ phần trăm tiến độ bằng biểu thức `CASE WHEN ... THEN FLOOR(100.0 * completed / total)`.
   - **Tham số:** 2 tham số `studentId` cho subquery tiến độ và bảng `registration`.
   - **Ánh xạ:** Đọc ResultSet và gán vào `List<Course>`.
2. **Lấy danh sách khóa học đề xuất (`loadRecommendedCourses`):**
   - **Bảng truy cập:** `course`, `setting`, `"user"`, `registration`, `lesson`.
   - **Mục đích:** Lấy tối đa 3 khóa học (`LIMIT 3`) có trạng thái `c.status = 'PUBLISHED'` mà học viên hiện tại **chưa từng đăng ký** thông qua điều kiện `NOT EXISTS (SELECT 1 FROM registration WHERE user_id = ? AND course_id = c.course_id)`. Sắp xếp theo số lượng học viên đông nhất (`ORDER BY student_count DESC`).
   - **Tham số:** 1 tham số `studentId`.
3. **Đếm số khóa học hoàn thành (`countCompletedCourses`):**
   - **SQL:** `SELECT COUNT(*) FROM registration WHERE user_id = ? AND status = 'COMPLETED'`
   - **Tham số:** 1 tham số `studentId`.
4. **Thống kê số bài học (`loadLessonStatistics`):**
   - **SQL:** Sử dụng mệnh đề `FILTER` của PostgreSQL:
     ```sql
     SELECT COUNT(*) FILTER (WHERE status = 'COMPLETED') AS completed_lessons,
            COUNT(*) FILTER (WHERE status = 'COMPLETED' AND completed_at >= date_trunc('week', CURRENT_TIMESTAMP)) AS completed_this_week
     FROM lesson_progress WHERE user_id = ?
     ```
   - **Tham số:** 1 tham số `studentId`.
5. **Đếm số bài kiểm tra đạt (`countPassedQuizzes`):**
   - **SQL:** `JOIN quiz_attempt` với `quiz`, đếm `COUNT(DISTINCT quiz_attempt.quiz_id)` với điều kiện `score >= pass_score` và `user_id = ?`.

---

### 2.6. Sơ đồ luồng (Student Dashboard)

```mermaid
sequenceDiagram
    autonumber
    actor Student as Học viên (Browser)
    participant Filter as EncodingFilter & AuthFilter
    participant Servlet as StudentHomeServlet
    participant DAO as StudentDashboardDAO
    participant DB as PostgreSQL
    participant JSP as home.jsp
    participant JS as student-home.js

    Student->>Filter: GET /student/home
    Filter->>Filter: Kiểm tra Session (authUser != null && ACTIVE)
    Filter->>Servlet: doFilter() -> doGet()
    Servlet->>Servlet: authorize("STUDENT")
    Servlet->>DAO: loadDashboard(studentId)
    DAO->>DB: Thực thi 5 câu truy vấn SQL (JDBC)
    DB-->>DAO: Trả về các ResultSet
    DAO-->>Servlet: Trả về đối tượng DashboardData
    Servlet->>Servlet: request.setAttribute(8 biến dữ liệu)
    Servlet->>JSP: forward(request, response)
    JSP-->>Student: Trả về mã HTML
    Student->>JS: DOMContentLoaded
    JS->>JS: Xử lý phân trang & dropdown lọc trên DOM
```

---

## 3. Lesson View

### 3.1. Các file liên quan

| File | Vai trò trong luồng |
| :--- | :--- |
| [EncodingFilter.java](src/main/java/com/lms/filter/EncodingFilter.java) | Thiết lập UTF-8 cho request/response |
| [AuthFilter.java](src/main/java/com/lms/filter/AuthFilter.java) | Kiểm tra đăng nhập với các route bắt đầu bằng `/student/` |
| [BaseServlet.java](src/main/java/com/lms/controller/BaseServlet.java) | Lớp cha cung cấp phương thức `render()` để forward sang JSP |
| [LessonViewServlet.java](src/main/java/com/lms/controller/LessonViewServlet.java) | Servlet xử lý URL `/student/lesson` và `/lesson` (GET tải bài học, POST cập nhật trạng thái hoàn thành) |
| [MockLessonData.java](src/main/java/com/lms/mock/MockLessonData.java) | Nguồn dữ liệu mô phỏng trong bộ nhớ RAM (`ConcurrentHashMap`) cung cấp module, bài học, video và nội dung HTML |
| [LessonViewDTO.java](src/main/java/com/lms/dto/LessonViewDTO.java) | DTO tổng hợp thông tin màn hình học bài (tiến độ, danh sách module, bài học trước/sau) |
| [StudentModuleDTO.java](src/main/java/com/lms/dto/StudentModuleDTO.java) | DTO đại diện cho một chương/học phần và danh sách bài học con |
| [StudentLessonDTO.java](src/main/java/com/lms/dto/StudentLessonDTO.java) | DTO chi tiết một bài học (`lessonId`, `title`, `videoUrl`, `contentHtml`, `completed`) |
| [lesson-view.jsp](src/main/webapp/WEB-INF/views/student/lesson-view.jsp) | Giao diện hiển thị: Sidebar accordion bên trái; Video, nội dung bài học và nút hoàn thành bên phải |
| [header.jsp](src/main/webapp/WEB-INF/views/common/header.jsp) | Thanh điều hướng đầu trang |
| [footer-mycourses.jsp](src/main/webapp/WEB-INF/views/common/footer-mycourses.jsp) | Chân trang dành riêng cho giao diện học bài |
| [lesson-view.css](src/main/webapp/assets/css/lesson-view.css) | Định kiểu cho thanh sidebar accordion, khung video tỷ lệ 16:9 và bài giảng |
| [lesson-view.js](src/main/webapp/assets/js/lesson-view.js) | Script xử lý sự kiện click nút hoàn thành, gửi AJAX và cập nhật DOM không reload |

---

### 3.2. Luồng hoạt động tổng thể

Chức năng gồm 2 luồng thao tác thực tế:

#### A. Luồng tải trang học bài (HTTP GET)
1. Người dùng truy cập URL `/student/lesson?courseId=<ID>&lessonId=<ID>`.
2. [LessonViewServlet.java](src/main/java/com/lms/controller/LessonViewServlet.java) nhận request tại `doGet()`.
3. Servlet đọc tham số `courseId` (mặc định là `1L` nếu thiếu) và `lessonId` (mặc định là `null`).
4. Servlet gọi `MockLessonData.getLessonView(courseId, lessonId)` trong [MockLessonData.java](src/main/java/com/lms/mock/MockLessonData.java).
5. [MockLessonData.java](src/main/java/com/lms/mock/MockLessonData.java) tìm kiếm trong bộ nhớ RAM:
   - Nếu `lessonId` không truyền, tự động chọn bài học đầu tiên chưa hoàn thành.
   - Xác định bài học trước (`prevLesson`) và bài học kế tiếp (`nextLesson`).
   - Mở rộng accordion của module chứa bài hiện tại (`expanded = true`).
   - Tính toán lại tiến độ phần trăm khóa học `recalculateProgress()`.
6. Servlet nạp `lessonView`, `course`, `currentLesson`, `prevLesson`, `nextLesson`, `modules`, `studentName` vào request scope.
7. Servlet gọi `render(request, response, "student/lesson-view")` trong [BaseServlet.java](src/main/java/com/lms/controller/BaseServlet.java) để forward sang [lesson-view.jsp](src/main/webapp/WEB-INF/views/student/lesson-view.jsp).
8. JSP kết xuất mã HTML hoàn chỉnh và trả về trình duyệt.

#### B. Luồng đánh dấu hoàn thành bài học (HTTP POST qua AJAX)
1. Học viên bấm nút `#lvCompleteBtn` trên giao diện.
2. [lesson-view.js](src/main/webapp/assets/js/lesson-view.js) chặn hành vi mặc định, gửi request POST ngầm bằng `fetch()` tới `/student/lesson` kèm body: `action=toggleComplete&courseId=<ID>&lessonId=<ID>` và header `X-Requested-With: XMLHttpRequest`.
3. [LessonViewServlet.java](src/main/java/com/lms/controller/LessonViewServlet.java) nhận request tại `doPost()`.
4. Servlet gọi `MockLessonData.toggleLessonComplete(courseId, lessonId)` trong [MockLessonData.java](src/main/java/com/lms/mock/MockLessonData.java) để đảo ngược trạng thái `completed`.
5. Servlet gọi tiếp `MockLessonData.getLessonView(courseId, lessonId)` để lấy số liệu tiến độ mới.
6. Nhận diện header `XMLHttpRequest`, Servlet ghi trực tiếp dữ liệu JSON vào response:
   ```json
   {"success": true, "completed": true, "progressPercent": 45, "completedLessons": 5, "totalLessons": 11, "remainingLessons": 6}
   ```
7. [lesson-view.js](src/main/webapp/assets/js/lesson-view.js) nhận JSON và cập nhật trạng thái nút bấm, thanh progress bar và icon bài học trên sidebar mà không tải lại trang.

---

### 3.3. FE — JSP, JavaScript và CSS

- **Điểm chuyển sang Lesson View:**
  - Từ chi tiết khóa học công khai [public_detail.jsp](src/main/webapp/WEB-INF/views/course/public_detail.jsp): `<a href="${pageContext.request.contextPath}/student/lesson?courseId=${course.courseId}">`.
  - Từ màn hình sau thanh toán [checkout.jsp](src/main/webapp/WEB-INF/views/course/checkout.jsp): `<a href="${pageContext.request.contextPath}/student/lesson?courseId=${course.courseId}">`.
  - Từ controller đăng ký khóa miễn phí [EnrollFreeServlet.java](src/main/java/com/lms/controller/EnrollFreeServlet.java).
- **Thành phần hiển thị trên [lesson-view.jsp](src/main/webapp/WEB-INF/views/student/lesson-view.jsp):**
  - **Sidebar trái:** Tiến độ khóa học (`${course.progressPercent}%`), danh sách module dạng accordion lặp qua `${modules}`. Mỗi bài học có icon trạng thái tương ứng (`completed` - dấu tích xanh, `in-progress` - icon play, `not-started` - hình tròn). Link bài học: `${pageContext.request.contextPath}/student/lesson?courseId=${course.courseId}&lessonId=${les.lessonId}`.
  - **Cột phải:**
    - Breadcrumb điều hướng dẫn về `/student/home` và `/student/my-courses`.
    - Nút đánh dấu hoàn thành `#lvCompleteBtn` chứa `data-course-id` và `data-lesson-id`.
    - Thẻ video: Kiểm tra `<c:if test="${not empty currentLesson.videoUrl}">`, hiển thị thẻ `<iframe>` nhúng URL video.
    - Nội dung bài giảng: Render bằng `<c:out value="${currentLesson.contentHtml}" escapeXml="false" />` để hiển thị đầy đủ định dạng HTML.
    - Thanh điều hướng chân trang: Nút *"Bài trước"* (`prevLesson`) và *"Bài tiếp theo"* (`nextLesson`).
- **Tương tác Client-side trong [lesson-view.js](src/main/webapp/assets/js/lesson-view.js):**
  - Gắn sự kiện `click` vào `#lvCompleteBtn`, gửi payload qua `fetch()` dạng `POST`.
  - Khi nhận response JSON, đổi class nút bấm giữa `.lv-complete-btn` (đã xong) và `.uncompleted` (chưa xong); cập nhật style `width` của `.lv-progress-bar-fill`; thay đổi icon và nhãn của bài học đang active trong sidebar.
  - Cung cấp hàm `copyCode(button)` hỗ trợ sao chép các khối mã nguồn bài giảng vào clipboard.

---

### 3.4. BE — Servlet, Service, DAO và Model/DTO

- **Xử lý GET trong [LessonViewServlet.java](src/main/java/com/lms/controller/LessonViewServlet.java):**
  ```java
  Long courseId = parseLong(request.getParameter("courseId"), 1L);
  Long lessonId = parseLong(request.getParameter("lessonId"), null);
  LessonViewDTO lessonView = MockLessonData.getLessonView(courseId, lessonId);

  request.setAttribute("lessonView", lessonView);
  request.setAttribute("course", lessonView);
  request.setAttribute("currentLesson", lessonView.getCurrentLesson());
  request.setAttribute("prevLesson", lessonView.getPrevLesson());
  request.setAttribute("nextLesson", lessonView.getNextLesson());
  request.setAttribute("modules", lessonView.getModules());
  request.setAttribute("studentName", "Tris Student"); // Hardcode giá trị hiển thị

  render(request, response, "student/lesson-view");
  ```
- **Xử lý POST cập nhật hoàn thành trong [LessonViewServlet.java](src/main/java/com/lms/controller/LessonViewServlet.java):**
  ```java
  if ("toggleComplete".equalsIgnoreCase(action) || "markComplete".equalsIgnoreCase(action)) {
      if (lessonId != null) {
          boolean completed = MockLessonData.toggleLessonComplete(courseId, lessonId);
          LessonViewDTO updatedView = MockLessonData.getLessonView(courseId, lessonId);
          if ("XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))) {
              response.setContentType("application/json;charset=UTF-8");
              response.getWriter().write(String.format(
                  "{\"success\": true, \"completed\": %b, \"progressPercent\": %d, ...}",
                  completed, updatedView.getProgressPercent(), ...));
              return;
          }
      }
  }
  ```
- **Tầng dữ liệu mô phỏng trong [MockLessonData.java](src/main/java/com/lms/mock/MockLessonData.java):**
  - Lưu trữ dữ liệu trong biến tĩnh: `private static final Map<Long, CourseDataHolder> COURSE_STORE = new ConcurrentHashMap<>();`.
  - Phương thức `getLessonView(Long courseId, Long requestedLessonId)`: Khởi tạo DTO, tính toán `currentIndex` để gắn bài trước/sau, mở module tương ứng và gọi `recalculateProgress()`.
  - Phương thức `toggleLessonComplete(Long courseId, Long lessonId)`: Tìm bài học theo ID trong `COURSE_STORE`, đảo ngược `completed = !completed`, đổi text status và tính lại số lượng hoàn thành của module.
- **Các DTO liên quan:**
  - [LessonViewDTO.java](src/main/java/com/lms/dto/LessonViewDTO.java): Đóng gói toàn bộ thông tin màn hình.
  - [StudentModuleDTO.java](src/main/java/com/lms/dto/StudentModuleDTO.java): Đại diện từng module.
  - [StudentLessonDTO.java](src/main/java/com/lms/dto/StudentLessonDTO.java): Đại diện từng bài học.

---

### 3.5. Database

- **Hiện trạng thực tế trong code:**
  - Trong luồng thực thi của [LessonViewServlet.java](src/main/java/com/lms/controller/LessonViewServlet.java), **không có bất kỳ kết nối JDBC hay câu lệnh SQL nào được gọi đến PostgreSQL**. Toàn bộ dữ liệu hiển thị và trạng thái bài học được xử lý trên RAM qua [MockLessonData.java](src/main/java/com/lms/mock/MockLessonData.java).
- **Bảng tương ứng đã có trong schema ([learningmanagement.sql](learningmanagement.sql)):**
  - Bảng `course`: Lưu thông tin khóa học.
  - Bảng `module`: Lưu học phần theo khóa (`course_id`, `order_index`).
  - Bảng `lesson`: Lưu bài học (`module_id`, `course_id`, `title`, `order_index`).
  - Bảng `lesson_progress`: Lưu tiến độ (`user_id`, `lesson_id`, `status`, `completed_at`).
  *(Lưu ý: Mặc dù schema đã sẵn sàng, Servlet hiện tại chưa kết nối đến các bảng này).*

---

### 3.6. Sơ đồ luồng (Lesson View)

```mermaid
sequenceDiagram
    autonumber
    actor Student as Học viên (Browser)
    participant JS as lesson-view.js
    participant Servlet as LessonViewServlet
    participant Mock as MockLessonData (RAM)
    participant JSP as lesson-view.jsp

    rect rgb(240, 248, 255)
    note over Student, JSP: 1. LUỒNG TẢI TRANG (HTTP GET)
    Student->>Servlet: GET /student/lesson?courseId=1&lessonId=2
    Servlet->>Mock: getLessonView(1L, 2L)
    Mock-->>Servlet: Trả về đối tượng LessonViewDTO
    Servlet->>Servlet: request.setAttribute(lessonView, currentLesson, modules, ...)
    Servlet->>JSP: forward()
    JSP-->>Student: Render HTML (Iframe video, Rich content HTML)
    end

    rect rgb(255, 250, 240)
    note over Student, JSP: 2. LUỒNG ĐÁNH DẤU HOÀN THÀNH (HTTP POST AJAX)
    Student->>JS: Bấm nút "#lvCompleteBtn"
    JS->>Servlet: POST /student/lesson (action=toggleComplete, X-Requested-With=XMLHttpRequest)
    Servlet->>Mock: toggleLessonComplete(1L, 2L)
    Mock-->>Servlet: Trả về trạng thái completed mới
    Servlet->>Mock: getLessonView(1L, 2L)
    Mock-->>Servlet: Trả về updatedView
    Servlet-->>JS: JSON {"success":true, "completed":true, "progressPercent":...}
    JS->>JS: Cập nhật DOM (nút bấm, progress bar, icon sidebar)
    end
```

---

## 4. Tóm tắt luồng code

### 4.1. Tóm tắt Student Dashboard
```
[Browser] GET /student/home
   │
   ▼
[EncodingFilter.java] (Đặt charset UTF-8)
   │
   ▼
[AuthFilter.java] (Kiểm tra session authUser != null && ACTIVE)
   │
   ▼
[StudentHomeServlet.java] (doGet: kiểm tra role "STUDENT" qua BaseServlet.authorize())
   │
   ▼
[StudentDashboardDAO.java] (loadDashboard: chạy 5 query SQL qua JDBC PreparedStatement)
   │
   ▼
[PostgreSQL Database] (Truy vấn các bảng registration, course, setting, "user", lesson_progress, quiz_attempt)
   │
   ▼
[StudentHomeServlet.java] (Nhận DashboardData, gán 8 thuộc tính vào request)
   │
   ▼
[home.jsp] (JSTL/EL render HTML, 4 thẻ thống kê và 2 danh sách khóa học)
   │
   ▼
[student-home.js] (Client-side: phân trang 3 item/trang và lọc khóa học đề xuất)
   │
   ▼
[Browser hiển thị kết quả]
```

### 4.2. Tóm tắt Lesson View
```
[Browser] GET /student/lesson?courseId=1&lessonId=2
   │
   ▼
[LessonViewServlet.java] (doGet: đọc courseId, lessonId)
   │
   ▼
[MockLessonData.java] (Lấy dữ liệu từ bộ nhớ RAM: COURSE_STORE ConcurrentHashMap)
   │
   ▼
[LessonViewServlet.java] (Gán LessonViewDTO, currentLesson, modules vào request)
   │
   ▼
[lesson-view.jsp] (Render thanh sidebar accordion, iframe video và nội dung bài giảng HTML)
   │
   ▼
[lesson-view.js] (Bắt sự kiện click nút hoàn thành -> POST AJAX -> Servlet -> MockLessonData -> trả về JSON -> cập nhật DOM)
   │
   ▼
[Browser cập nhật trạng thái]
```
