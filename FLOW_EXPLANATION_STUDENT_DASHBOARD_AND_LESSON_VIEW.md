# Tài liệu Giải thích Từng Dòng Code: LessonViewServlet & StudentHomeServlet

Tài liệu này được biên soạn chi tiết theo yêu cầu:
- **Phần 1:** Giải thích từng dòng code và ý nghĩa của file [LessonViewServlet.java](file:///d:/SWP391/SE2051-NET_SWP391_G6/src/main/java/com/lms/controller/LessonViewServlet.java) (Màn hình xem & học bài giảng).
- **Phần 2:** Giải thích từng dòng code và ý nghĩa của file [StudentHomeServlet.java](file:///d:/SWP391/SE2051-NET_SWP391_G6/src/main/java/com/lms/controller/StudentHomeServlet.java) (Màn hình Student Dashboard / Trang chủ học viên).
- **Phần 3:** Tóm tắt kiến trúc luồng dữ liệu (End-to-End Flow) và cơ sở dữ liệu liên quan.

---

# PHẦN 1: GIẢI THÍCH CHI TIẾT TỪNG DÒNG CODE CỦA `LessonViewServlet.java`

Đường dẫn file: [LessonViewServlet.java](file:///d:/SWP391/SE2051-NET_SWP391_G6/src/main/java/com/lms/controller/LessonViewServlet.java)  
Servlet này phụ trách toàn bộ logic hiển thị nội dung học (video, bài giảng lý thuyết HTML, cây chương mục Sidebar) và xử lý sự kiện bấm nút hoàn thành bài học qua AJAX.

### 1. Khai báo Package và Import thư viện (Dòng 1 – 11)

```java
1: package com.lms.controller;
2: 
3: import com.lms.dto.LessonViewDTO;
4: import com.lms.mock.MockLessonData;
5: import jakarta.servlet.ServletException;
6: import jakarta.servlet.annotation.WebServlet;
7: import jakarta.servlet.http.HttpServletRequest;
8: import jakarta.servlet.http.HttpServletResponse;
9: 
10: import java.io.IOException;
```

- **Dòng 1 (`package com.lms.controller;`):** Định vị lớp này thuộc package controller trong kiến trúc MVC của ứng dụng.
- **Dòng 3 (`import com.lms.dto.LessonViewDTO;`):** Nhập đối tượng DTO (Data Transfer Object) dùng để đóng gói toàn bộ dữ liệu của trang học bài (thông tin khóa, bài học hiện tại, bài trước/sau, danh sách modules, % tiến độ).
- **Dòng 4 (`import com.lms.mock.MockLessonData;`):** Nhập lớp dữ liệu mẫu chạy trên bộ nhớ RAM (In-memory storage bằng `ConcurrentHashMap`) lưu trữ các bài học và trạng thái hoàn thành.
- **Dòng 5 – 8 (`import jakarta.servlet...`):** Nhập các lớp chuẩn của Jakarta EE Servlet (`HttpServletRequest`, `HttpServletResponse`, `ServletException`, `@WebServlet`) để xử lý giao thức HTTP.
- **Dòng 10 (`import java.io.IOException;`):** Ngoại lệ I/O phát sinh khi đọc ghi luồng dữ liệu mạng.

---

### 2. Định nghĩa Servlet và URL Mapping (Dòng 18 – 20)

```java
18: @WebServlet(urlPatterns = {"/student/lesson", "/lesson"})
19: public class LessonViewServlet extends BaseServlet {
20: 
```

- **Dòng 18 (`@WebServlet(urlPatterns = {"/student/lesson", "/lesson"})`):** Ánh xạ Servlet với 2 đường dẫn URL. Người dùng có thể truy cập qua `/student/lesson` hoặc `/lesson`.
- **Dòng 19 (`public class LessonViewServlet extends BaseServlet`):** Khai báo lớp `LessonViewServlet` kế thừa từ `BaseServlet`, giúp sử dụng lại các hàm dùng chung như `render()`, `authorize()`, `getCurrentUser()`.

---

### 3. Phương thức `doGet` — Hiển thị nội dung bài học (Dòng 21 – 42)

```java
21:     @Override
22:     protected void doGet(HttpServletRequest request, HttpServletResponse response)
23:             throws ServletException, IOException {
24: 
25:         /* ── Đọc tham số ── */
26:         Long courseId = parseLong(request.getParameter("courseId"), 1L);
27:         Long lessonId = parseLong(request.getParameter("lessonId"), null);
28: 
29:         /* ── Lấy dữ liệu bài học ── */
30:         LessonViewDTO lessonView = MockLessonData.getLessonView(courseId, lessonId);
31: 
32:         /* ── Đưa vào request ── */
33:         request.setAttribute("lessonView", lessonView);
34:         request.setAttribute("course", lessonView);
35:         request.setAttribute("currentLesson", lessonView.getCurrentLesson());
36:         request.setAttribute("prevLesson", lessonView.getPrevLesson());
37:         request.setAttribute("nextLesson", lessonView.getNextLesson());
38:         request.setAttribute("modules", lessonView.getModules());
39:         request.setAttribute("studentName", "Tris Student");
40: 
41:         render(request, response, "student/lesson-view");
42:     }
```

- **Dòng 21 – 23:** Ghi đè phương thức `doGet` để tiếp nhận HTTP GET request khi học viên truy cập trang học bài.
- **Dòng 26 (`Long courseId = parseLong(request.getParameter("courseId"), 1L);`):** Đọc mã khóa học từ Query String `?courseId=...`. Nếu rỗng hoặc không hợp lệ, gán giá trị mặc định là khóa học số `1L`.
- **Dòng 27 (`Long lessonId = parseLong(request.getParameter("lessonId"), null);`):** Đọc mã bài học `?lessonId=...`. Nếu rỗng, gán `null` để lớp dữ liệu tự động mở bài học chưa hoàn thành đầu tiên.
- **Dòng 30 (`LessonViewDTO lessonView = MockLessonData.getLessonView(courseId, lessonId);`):** Gọi tầng dữ liệu để lấy toàn bộ thông tin chi tiết bài học, tính toán lại % tiến độ và xác định bài học liền kề.
- **Dòng 33 (`request.setAttribute("lessonView", lessonView);`):** Đưa đối tượng DTO vào request scope dưới tên `"lessonView"`.
- **Dòng 34 (`request.setAttribute("course", lessonView);`):** Gán alias `"course"` để file JSP có thể gọi ngắn gọn `${course.progressPercent}` hoặc `${course.courseTitle}`.
- **Dòng 35 (`request.setAttribute("currentLesson", lessonView.getCurrentLesson());`):** Đưa DTO bài học hiện tại (chứa link video, tiêu đề, nội dung HTML bài giảng) sang JSP.
- **Dòng 36 – 37 (`prevLesson` & `nextLesson`):** Đưa bài học liền trước và bài học liền sau sang JSP để phục vụ cho 2 nút điều hướng chuyển bài ở cuối màn hình.
- **Dòng 38 (`request.setAttribute("modules", lessonView.getModules());`):** Đưa danh sách các chương/module cùng các bài học con để render Sidebar accordion bên trái.
- **Dòng 39 (`request.setAttribute("studentName", "Tris Student");`):** Thiết lập tên học viên hiển thị trên thanh điều hướng/header.
- **Dòng 41 (`render(request, response, "student/lesson-view");`):** Gọi hàm tiện ích từ `BaseServlet` để chuyển tiếp (forward) dữ liệu sang View `lesson-view.jsp` tại đường dẫn `/WEB-INF/views/student/lesson-view.jsp`.

---

### 4. Phương thức `doPost` — Xử lý đánh dấu hoàn thành bài học (Dòng 44 – 80)

```java
44:     @Override
45:     protected void doPost(HttpServletRequest request, HttpServletResponse response)
46:             throws ServletException, IOException {
47: 
48:         String action = request.getParameter("action");
49:         Long courseId = parseLong(request.getParameter("courseId"), 1L);
50:         Long lessonId = parseLong(request.getParameter("lessonId"), null);
51: 
52:         if ("toggleComplete".equalsIgnoreCase(action) || "markComplete".equalsIgnoreCase(action)) {
53:             if (lessonId != null) {
54:                 boolean completed = MockLessonData.toggleLessonComplete(courseId, lessonId);
55:                 LessonViewDTO updatedView = MockLessonData.getLessonView(courseId, lessonId);
56: 
57:                 // Nếu là AJAX request, trả về JSON
58:                 String requestedWith = request.getHeader("X-Requested-With");
59:                 if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
60:                     response.setContentType("application/json;charset=UTF-8");
61:                     response.getWriter().write(String.format(
62:                             "{\"success\": true, \"completed\": %b, \"progressPercent\": %d, \"completedLessons\": %d, \"totalLessons\": %d, \"remainingLessons\": %d}",
63:                             completed,
64:                             updatedView.getProgressPercent(),
65:                             updatedView.getCompletedLessons(),
66:                             updatedView.getTotalLessons(),
67:                             updatedView.getRemainingLessons()
68:                     ));
69:                     return;
70:                 }
71:             }
72:         }
73: 
74:         // Redirect lại trang bài học
75:         String redirectUrl = request.getContextPath() + "/student/lesson?courseId=" + courseId;
76:         if (lessonId != null) {
77:             redirectUrl += "&lessonId=" + lessonId;
78:         }
79:         response.sendRedirect(redirectUrl);
80:     }
```

- **Dòng 44 – 46:** Ghi đè phương thức `doPost` tiếp nhận HTTP POST request khi học viên bấm nút "Đánh dấu hoàn thành" / "Đã hoàn thành".
- **Dòng 48 – 50:** Trích xuất các tham số từ Form/Body request gồm `action` (hành động), `courseId` (mã khóa học) và `lessonId` (mã bài học).
- **Dòng 52 (`if ("toggleComplete".equalsIgnoreCase(action) || "markComplete".equalsIgnoreCase(action))`):** Kiểm tra loại hành động gửi lên có phải là yêu cầu bật/tắt trạng thái hoàn thành hay không.
- **Dòng 53 (`if (lessonId != null)`):** Đảm bảo mã bài học hợp lệ trước khi cập nhật.
- **Dòng 54 (`boolean completed = MockLessonData.toggleLessonComplete(courseId, lessonId);`):** Đảo ngược trạng thái hoàn thành của bài học (nếu đang `false` chuyển thành `true`, và ngược lại).
- **Dòng 55 (`LessonViewDTO updatedView = MockLessonData.getLessonView(courseId, lessonId);`):** Lấy lại dữ liệu khóa học mới nhất sau khi đã tính toán lại % tiến độ toàn khóa.
- **Dòng 58 – 59:** Đọc header HTTP `X-Requested-With` để xác định đây có phải là request AJAX từ JavaScript phía Client hay không (`"XMLHttpRequest"`).
- **Dòng 60 (`response.setContentType("application/json;charset=UTF-8");`):** Khai báo kiểu phản hồi trả về là dữ liệu JSON hỗ trợ tiếng Việt có dấu.
- **Dòng 61 – 68 (`response.getWriter().write(...)`):** Viết trực tiếp chuỗi JSON trả về cho trình duyệt gồm: trạng thái `success`, cờ `completed`, tỉ lệ tiến độ mới `progressPercent`, số bài xong `completedLessons`, tổng bài `totalLessons` và số bài còn lại `remainingLessons`.
- **Dòng 69 (`return;`):** Kết thúc hàm ngay lập tức cho luồng AJAX, không thực hiện chuyển hướng.
- **Dòng 74 – 79 (`response.sendRedirect(...)`):** Cơ chế dự phòng (fallback) nếu người dùng tắt JavaScript hoặc gửi form POST truyền thống; hệ thống sẽ reload trang bài học tương ứng.

---

### 5. Hàm tiện ích ép kiểu `parseLong` (Dòng 82 – 91)

```java
82:     private Long parseLong(String val, Long defaultVal) {
83:         if (val == null || val.trim().isEmpty()) {
84:             return defaultVal;
85:         }
86:         try {
87:             return Long.parseLong(val.trim());
88:         } catch (NumberFormatException e) {
89:             return defaultVal;
90:         }
91:     }
```

- **Dòng 82 – 85:** Nhận vào một chuỗi `val` và giá trị mặc định `defaultVal`. Nếu chuỗi là `null` hoặc chuỗi rỗng thì trả về `defaultVal`.
- **Dòng 86 – 90:** Ép chuỗi sang kiểu `Long`. Nếu phát sinh lỗi định dạng số (`NumberFormatException`), phương thức bắt lỗi an toàn và trả về giá trị mặc định, tránh làm sập ứng dụng.

---

# PHẦN 2: GIẢI THÍCH CHI TIẾT TỪNG DÒNG CODE CỦA `StudentHomeServlet.java`

Đường dẫn file: [StudentHomeServlet.java](file:///d:/SWP391/SE2051-NET_SWP391_G6/src/main/java/com/lms/controller/StudentHomeServlet.java)  
Servlet này là Controller trung tâm của trang chủ học sinh (Student Dashboard), chịu trách nhiệm xác thực phân quyền `STUDENT`, truy vấn cơ sở dữ liệu PostgreSQL thực tế để tính toán 4 thẻ số liệu thống kê, danh sách khóa học đang theo học và danh sách khóa học đề xuất.

### 1. Khai báo Package và Import thư viện (Dòng 1 – 15)

```java
1: package com.lms.controller;
2: 
3: import com.lms.dao.StudentDashboardDAO;
4: import com.lms.dao.StudentDashboardDAO.DashboardData;
5: import com.lms.model.User;
6: import jakarta.servlet.ServletException;
7: import jakarta.servlet.annotation.WebServlet;
8: import jakarta.servlet.http.HttpServletRequest;
9: import jakarta.servlet.http.HttpServletResponse;
10: 
11: import java.io.IOException;
12: import java.sql.SQLException;
13: import java.util.logging.Level;
14: import java.util.logging.Logger;
```

- **Dòng 1 (`package com.lms.controller;`):** Khai báo package chứa controller.
- **Dòng 3 – 4 (`import com.lms.dao.StudentDashboardDAO;`):** Nhập lớp DAO thực hiện các truy vấn SQL vào cơ sở dữ liệu PostgreSQL và cấu trúc record `DashboardData` chứa các kết quả thống kê.
- **Dòng 5 (`import com.lms.model.User;`):** Nhập Model thực thể Người dùng (User).
- **Dòng 6 – 9 (`import jakarta.servlet...`):** Nhập các lớp Servlet của Jakarta EE.
- **Dòng 11 – 14 (`import java.sql.SQLException;`, `Logger`):** Nhập các thư viện ghi log lỗi hệ thống và bắt lỗi khi tương tác với Database.

---

### 2. Định nghĩa Servlet và Khởi tạo Thuộc tính (Dòng 16 – 25)

```java
16: /**
17:  * Servlet điều khiển trang Student Home / Student Dashboard.
18:  * URL: /student/home
19:  */
20: @WebServlet(urlPatterns = {"/student/home", "/student/dashboard"})
21: public class StudentHomeServlet extends BaseServlet {
22: 
23:     private static final Logger LOGGER = Logger.getLogger(StudentHomeServlet.class.getName());
24:     private final StudentDashboardDAO dashboardDAO = new StudentDashboardDAO();
25: 
```

- **Dòng 20 (`@WebServlet(urlPatterns = {"/student/home", "/student/dashboard"})`):** Ánh xạ cả 2 URL `/student/home` và `/student/dashboard` về Servlet này.
- **Dòng 21 (`public class StudentHomeServlet extends BaseServlet`):** Kế thừa lớp cha `BaseServlet` để dùng các cơ chế kiểm tra phân quyền và render JSP.
- **Dòng 23 (`LOGGER`):** Khởi tạo đối tượng ghi log cho lớp `StudentHomeServlet`.
- **Dòng 24 (`dashboardDAO`):** Khởi tạo đối tượng `StudentDashboardDAO` để chuẩn bị kết nối JDBC và chạy các câu lệnh SQL.

---

### 3. Phương thức `doGet` — Điều phối dữ liệu Dashboard (Dòng 26 – 56)

```java
26:     @Override
27:     protected void doGet(HttpServletRequest request, HttpServletResponse response)
28:             throws ServletException, IOException {
29: 
30:         if (!authorize(request, response, "STUDENT")) {
31:             return;
32:         }
33: 
34:         User currentUser = getCurrentUser(request);
35:         String studentName = currentUser.getFullName();
36:         DashboardData dashboardData;
37:         try {
38:             dashboardData = dashboardDAO.loadDashboard(currentUser.getUserId());
39:         } catch (SQLException exception) {
40:             LOGGER.log(Level.SEVERE, "Could not load the student dashboard.", exception);
41:             dashboardData = DashboardData.empty();
42:             request.setAttribute("dashboardError", true);
43:         }
44: 
45:         request.setAttribute("studentName", studentName);
46:         request.setAttribute("learningCourses", dashboardData.learningCourses());
47:         request.setAttribute("recommendedCourses", dashboardData.recommendedCourses());
48:         request.setAttribute("learningCourseCount", dashboardData.learningCourses().size());
49:         request.setAttribute("completedCourseCount", dashboardData.completedCourseCount());
50:         request.setAttribute("completedLessonCount", dashboardData.completedLessonCount());
51:         request.setAttribute("completedLessonsThisWeek", dashboardData.completedLessonsThisWeek());
52:         request.setAttribute("passedQuizCount", dashboardData.passedQuizCount());
53: 
54:         render(request, response, "student/home");
55:     }
56: }
```

- **Dòng 26 – 28:** Ghi đè phương thức `doGet` tiếp nhận yêu cầu khi học viên vào trang Dashboard.
- **Dòng 30 – 32 (`if (!authorize(request, response, "STUDENT")) { return; }`):
  - **Ý nghĩa bảo mật cực kỳ quan trọng:** Gọi hàm `authorize()` từ `BaseServlet`. Hàm này kiểm tra xem trong Session đã có tài khoản đăng nhập hay chưa và người dùng đó có vai trò (Role) là `"STUDENT"` hay không.
  - Nếu chưa đăng nhập hoặc sai quyền, `authorize()` tự động chuyển hướng người dùng về `/login` hoặc trang lỗi 403 và trả về `false`, Servlet lập tức gọi `return;` để ngừng thực thi các đoạn code nhạy cảm bên dưới.
- **Dòng 34 (`User currentUser = getCurrentUser(request);`):** Lấy đối tượng `User` của học viên đang đăng nhập từ Session.
- **Dòng 35 (`String studentName = currentUser.getFullName();`):** Lấy họ và tên đầy đủ của học viên để chuẩn bị hiển thị lời chào trên Banner Dashboard.
- **Dòng 36 (`DashboardData dashboardData;`):** Khai báo biến chứa dữ liệu tổng hợp của Dashboard.
- **Dòng 37 – 39 (`try { dashboardData = dashboardDAO.loadDashboard(currentUser.getUserId()); }`):**
  - Mở khối `try-catch` an toàn khi làm việc với Database.
  - Truyền `userId` vào `dashboardDAO.loadDashboard()` để thực thi 5 câu lệnh SQL đồng thời (tính tiến độ khóa học, đếm bài hoàn thành, quiz đã đạt...).
- **Dòng 40 – 43 (`catch (SQLException exception) { ... }`):**
  - Bắt ngoại lệ nếu cơ sở dữ liệu PostgreSQL bị gián đoạn hoặc lỗi truy vấn SQL.
  - Ghi log lỗi vào hệ thống với cấp độ nghiêm trọng `SEVERE`.
  - Khởi tạo `dashboardData = DashboardData.empty()` (danh sách rỗng và các số đếm bằng 0) để trang web không bị crash (lỗi 500 trắng trang).
  - Đặt cờ `request.setAttribute("dashboardError", true);` để giao diện có thể thông báo người dùng tải lại trang nếu cần.
- **Dòng 45 (`request.setAttribute("studentName", studentName);`):** Đưa họ tên học viên sang JSP để hiển thị trên banner *"Chào mừng trở lại, [Tên học viên]!"*.
- **Dòng 46 (`request.setAttribute("learningCourses", dashboardData.learningCourses());`):** Nạp danh sách các khóa học học viên đang theo học (kèm % tiến độ của từng khóa) để JSP lặp qua hiển thị card.
- **Dòng 47 (`request.setAttribute("recommendedCourses", dashboardData.recommendedCourses());`):** Nạp danh sách các khóa học gợi ý (được sắp xếp theo số lượng học viên đông nhất và loại bỏ các khóa học sinh đã đăng ký).
- **Dòng 48 (`request.setAttribute("learningCourseCount", dashboardData.learningCourses().size());`):** Đếm số lượng khóa học đang học để hiển thị lên **Thẻ thống kê số 1**.
- **Dòng 49 (`request.setAttribute("completedCourseCount", dashboardData.completedCourseCount());`):** Nạp số khóa học đã hoàn thành (`status = 'COMPLETED'`) lên **Thẻ thống kê số 2**.
- **Dòng 50 (`request.setAttribute("completedLessonCount", dashboardData.completedLessonCount());`):** Nạp tổng số bài học đã hoàn thành lên **Thẻ thống kê số 3**.
- **Dòng 51 (`request.setAttribute("completedLessonsThisWeek", dashboardData.completedLessonsThisWeek());`):** Nạp số bài học hoàn thành trong tuần hiện tại lên dòng ghi chú nhỏ của thẻ thống kê bài học.
- **Dòng 52 (`request.setAttribute("passedQuizCount", dashboardData.passedQuizCount());`):** Nạp số lượng bài kiểm tra trắc nghiệm (Quiz) thi đạt lên **Thẻ thống kê số 4**.
- **Dòng 54 (`render(request, response, "student/home");`):** Gọi hàm của `BaseServlet` chuyển tiếp toàn bộ các dữ liệu vừa nạp sang file view `home.jsp` tại thư mục `/WEB-INF/views/student/home.jsp`.

---

# PHẦN 3: BẢNG SO SÁNH & TỔNG KẾT LUỒNG DỮ LIỆU

### 1. Bảng so sánh 2 Servlet

| Tiêu chí | `LessonViewServlet` (Màn học bài) | `StudentHomeServlet` (Trang chủ sinh viên) |
| :--- | :--- | :--- |
| **URL Mapping** | `/student/lesson`, `/lesson` | `/student/home`, `/student/dashboard` |
| **Nhiệm vụ chính** | Hiển thị bài giảng (video, bài viết) và đánh dấu hoàn thành bài học | Hiển thị tổng quan kết quả học tập (4 stat-cards, khóa đang học, khóa đề xuất) |
| **Phương thức HTTP** | Hỗ trợ cả `doGet` (xem) và `doPost` (hoàn thành) | Chỉ sử dụng `doGet` (lọc/phân trang xử lý ở JS) |
| **Nguồn dữ liệu** | `MockLessonData` (Bộ nhớ RAM `ConcurrentHashMap`) | `StudentDashboardDAO` (PostgreSQL Database qua JDBC) |
| **Phản hồi tương tác** | Hỗ trợ trả về JSON cho AJAX (`XMLHttpRequest`) | Forward toàn trang sang JSP (`render`) |
| **File View tương ứng** | [lesson-view.jsp](file:///d:/SWP391/SE2051-NET_SWP391_G6/src/main/webapp/WEB-INF/views/student/lesson-view.jsp) | [home.jsp](file:///d:/SWP391/SE2051-NET_SWP391_G6/src/main/webapp/WEB-INF/views/student/home.jsp) |
| **File JS tương ứng** | [lesson-view.js](file:///d:/SWP391/SE2051-NET_SWP391_G6/src/main/webapp/assets/js/lesson-view.js) | [student-home.js](file:///d:/SWP391/SE2051-NET_SWP391_G6/src/main/webapp/assets/js/student-home.js) |

---

### 2. Sơ đồ luồng End-to-End

```
                           LUỒNG 1: STUDENT DASHBOARD (GET)
[Học viên truy cập /student/home]
              │
              ▼
   [StudentHomeServlet.java]
              ├─► authorize(request, response, "STUDENT")  -> Kiểm tra Session & Quyền
              ├─► getCurrentUser(request)                 -> Lấy user_id
              ├─► StudentDashboardDAO.loadDashboard()     -> Thực thi SQL trên PostgreSQL:
              │     ├─ Lấy danh sách khóa đang học & tính % tiến độ
              │     ├─ Lấy khóa học đề xuất (chưa đăng ký, phổ biến nhất)
              │     ├─ Đếm số khóa học hoàn thành
              │     ├─ Đếm số bài học hoàn thành (tổng & trong tuần này)
              │     └─ Đếm số Quiz thi đạt điểm chuẩn
              ├─► Nạp 8 attributes vào Request Scope (studentName, learningCourses,...)
              └─► render("student/home") ──► [home.jsp] ──► [student-home.js lọc DOM & phân trang]


                         LUỒNG 2: LESSON VIEW (GET & POST AJAX)
[Học viên xem bài /student/lesson?courseId=1&lessonId=2]
              │
              ▼
   [LessonViewServlet.java: doGet()]
              ├─► parseLong(courseId), parseLong(lessonId)
              ├─► MockLessonData.getLessonView(courseId, lessonId) -> Lấy bài hiện tại, trước, sau, % tiến độ
              ├─► Nạp request attributes (currentLesson, modules, prevLesson, nextLesson,...)
              └─► render("student/lesson-view") ──► [lesson-view.jsp]

[Học viên bấm nút "Đánh dấu hoàn thành" trên giao diện]
              │
              ▼
   [lesson-view.js: fetch POST action=toggleComplete]
              │
              ▼
   [LessonViewServlet.java: doPost()]
              ├─► MockLessonData.toggleLessonComplete() -> Đảo ngược trạng thái hoàn thành
              ├─► MockLessonData.getLessonView()       -> Tính lại % tiến độ toàn khóa
              └─► Trả về JSON: {"success":true, "completed":true, "progressPercent":45,...}
                        │
                        ▼
            [lesson-view.js: nhận JSON] 
            (Cập nhật ngay thanh tiến độ & tick xanh Sidebar mà KHÔNG CẦN TẢI LẠI TRANG)
```
