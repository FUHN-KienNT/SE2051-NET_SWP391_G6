-- Populate the existing lesson rows only. Run after lesson_content_video_migration.sql.
-- Match by ID and titles; fill blank fields only so reruns preserve edited lesson content.
BEGIN;

UPDATE lesson AS lesson
SET content = COALESCE(NULLIF(BTRIM(lesson.content), ''), seed.content),
    video_url = COALESCE(NULLIF(BTRIM(lesson.video_url), ''), seed.video_url)
FROM (
    VALUES
    (
        1,
        'Xây dựng ứng dụng Web với Java Servlet & JSP',
        'Chương 1: Tổng quan kiến trúc Web & HTTP Protocol',
        'Bài 1.1: Giới thiệu giao thức HTTP và Client-Server',
        $lesson1$
<h2>Mục tiêu bài học</h2>
<p>Sau bài học, bạn có thể mô tả vai trò của client và server, giải thích một lượt trao đổi HTTP request/response, nhận biết các thành phần chính của thông điệp HTTP và dùng công cụ trình duyệt để quan sát request.</p>
<h2>1. Mô hình Client-Server</h2>
<p>Client là thành phần khởi tạo yêu cầu, thường là trình duyệt hoặc ứng dụng. Server nhận yêu cầu, kiểm tra đường dẫn và dữ liệu, thực hiện nghiệp vụ rồi trả về response. Hai phía giao tiếp qua mạng theo một giao thức đã thống nhất. Trong ứng dụng web, trình duyệt không gọi trực tiếp hàm Java trên server; nó gửi một thông điệp HTTP tới một URL và server chuyển thông điệp đó qua các tầng xử lý.</p>
<h2>2. Cấu trúc HTTP request và response</h2>
<p>Một request thường có method, path, phiên bản HTTP, headers và có thể có body. GET thường dùng để đọc dữ liệu; POST gửi dữ liệu để tạo hoặc xử lý; PUT/PATCH cập nhật; DELETE yêu cầu xóa. Response gồm status code, headers và body. Nhóm 2xx biểu thị thành công, 3xx điều hướng, 4xx thường là lỗi từ request, còn 5xx là lỗi khi server xử lý.</p>
<p>HTTP cơ bản không tự lưu trạng thái giữa hai request. Ứng dụng thường dùng cookie và session để nhận biết người dùng qua nhiều lượt gọi. HTTPS bổ sung mã hóa TLS để bảo vệ dữ liệu khi truyền.</p>
<h2>3. Ví dụ</h2>
<pre><code>GET /courses/12 HTTP/1.1
Host: example.edu
Accept: text/html</code></pre>
<p>Server có thể trả về <code>HTTP/1.1 200 OK</code>, header <code>Content-Type: text/html</code> và phần HTML. Nếu tài nguyên không tồn tại, status có thể là <code>404 Not Found</code>. Method và status code diễn tả ý nghĩa giao tiếp; chúng không thay thế việc kiểm tra quyền hoặc xác thực ở server.</p>
<h2>4. Thực hành</h2>
<ol><li>Mở một trang web, nhấn F12 và chọn tab Network.</li><li>Tải lại trang, chọn một request loại Document hoặc Fetch.</li><li>Ghi lại method, URL, status code, một request header và một response header.</li><li>Thử mở một đường dẫn không tồn tại và so sánh response.</li></ol>
<p><strong>Câu hỏi tự kiểm tra:</strong> Vì sao request GET không nên dùng để thay đổi dữ liệu? Một status 401 khác 404 ở điểm nào?</p>
$lesson1$,
        'https://www.youtube.com/embed/0dmis2XvLHk'
    ),
    (
        2,
        'Xây dựng ứng dụng Web với Java Servlet & JSP',
        'Chương 1: Tổng quan kiến trúc Web & HTTP Protocol',
        'Bài 1.2: Cài đặt môi trường Apache Tomcat',
        $lesson2$
<h2>Mục tiêu bài học</h2>
<p>Sau bài học, bạn có thể chuẩn bị JDK và Apache Tomcat 10, khởi động/dừng server, mở trang kiểm tra Tomcat và triển khai một ứng dụng WAR đơn giản.</p>
<h2>1. JDK và Servlet container</h2>
<p>JDK cung cấp compiler và runtime cần thiết để biên dịch/chạy ứng dụng Java. Tomcat là servlet container: nó nạp ứng dụng web, quản lý vòng đời Servlet/JSP, nhận kết nối HTTP và chuyển request tới ứng dụng. Tomcat 10 dùng namespace Jakarta Servlet, vì vậy project dùng <code>jakarta.servlet.*</code> cần một phiên bản Tomcat tương thích; không trộn thư viện <code>javax.servlet</code> cũ với Jakarta.</p>
<h2>2. Cài đặt trên Windows</h2>
<ol><li>Cài JDK phù hợp với project và kiểm tra <code>java -version</code> cùng <code>javac -version</code>.</li><li>Tải gói binary Apache Tomcat 10.x từ trang Apache Tomcat chính thức và giải nén vào thư mục không cần quyền quản trị.</li><li>Nếu cần, đặt <code>JAVA_HOME</code> tới thư mục JDK; không đặt nhầm vào thư mục <code>bin</code>.</li><li>Mở terminal tại thư mục <code>bin</code> của Tomcat và chạy <code>startup.bat</code>.</li><li>Mở <code>http://localhost:8080</code>. Dùng <code>shutdown.bat</code> để dừng server.</li></ol>
<h2>3. Triển khai ứng dụng</h2>
<p>Ứng dụng Maven dạng WAR được đóng gói bằng <code>mvn package</code>. Có thể chép WAR vào thư mục <code>webapps</code> của Tomcat hoặc triển khai qua manager nếu đã cấu hình quyền. Sau khi deploy, kiểm tra context path, log trong <code>logs</code> và lỗi khởi động. Chỉ mở cổng mạng cần thiết; server phát triển local không nên phơi trực tiếp ra Internet.</p>
<h2>4. Ví dụ và xử lý lỗi</h2>
<p>Nếu trình duyệt báo không kết nối được, kiểm tra Tomcat đã chạy và cổng 8080 có bị chương trình khác chiếm không. Nếu Tomcat khởi động nhưng ứng dụng lỗi 404, kiểm tra tên WAR/context path và mapping của Servlet. Nếu báo lỗi class hoặc API, kiểm tra phiên bản JDK, Tomcat và dependency Servlet trong <code>pom.xml</code>.</p>
<h2>5. Thực hành</h2>
<ol><li>Ghi lại phiên bản JDK và Tomcat đang dùng.</li><li>Khởi động Tomcat, mở trang mặc định và dừng server.</li><li>Đóng gói một ứng dụng WAR mẫu, deploy rồi truy cập một Servlet.</li><li>Đổi cổng HTTP trong cấu hình connector và xác nhận URL mới.</li></ol>
<p><strong>Câu hỏi tự kiểm tra:</strong> Vì sao ứng dụng dùng Jakarta Servlet cần Tomcat 10 thay vì một container chỉ hỗ trợ javax Servlet?</p>
$lesson2$,
        'https://www.youtube.com/embed/efCEyFX66a8'
    ),
    (
        3,
        'Xây dựng ứng dụng Web với Java Servlet & JSP',
        'Chương 2: Servlet, Request/Response và Session',
        'Bài 2.1: Vòng đời của Servlet (Servlet Lifecycle)',
        $lesson3$
<h2>Mục tiêu bài học</h2>
<p>Sau bài học, bạn có thể nêu các giai đoạn vòng đời Servlet, phân biệt <code>init</code>, <code>service</code> và <code>destroy</code>, đồng thời viết Servlet an toàn khi nhiều request được xử lý đồng thời.</p>
<h2>1. Ai quản lý vòng đời?</h2>
<p>Servlet container như Tomcat tạo và quản lý Servlet. Khi ứng dụng được deploy, container đọc cấu hình/mapping. Khi cần Servlet, container nạp class, tạo instance và gọi <code>init</code> một lần để khởi tạo tài nguyên. Sau đó mỗi request được xử lý qua <code>service</code>. Khi ứng dụng bị undeploy hoặc server dừng bình thường, container gọi <code>destroy</code> để giải phóng tài nguyên.</p>
<h2>2. Từng giai đoạn</h2>
<ul><li><code>init()</code>: chạy một lần cho instance; dùng cho cấu hình hoặc tài nguyên dùng chung, không đặt dữ liệu riêng của người dùng ở đây.</li><li><code>service(request, response)</code>: chạy theo request. Với <code>HttpServlet</code>, method này điều phối tới <code>doGet</code>, <code>doPost</code> và các handler tương ứng.</li><li><code>destroy()</code>: dọn tài nguyên như executor hoặc kết nối đặc biệt do Servlet sở hữu. Không nên giả định phương thức này luôn chạy nếu tiến trình bị tắt đột ngột.</li></ul>
<h2>3. Đồng thời và ví dụ</h2>
<p>Một instance Servlet có thể phục vụ nhiều request đồng thời trên các thread khác nhau. Vì vậy, không lưu dữ liệu tạm của từng request vào field mutable dùng chung.</p>
<pre><code>@WebServlet("/hello")
public class HelloServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().println("Xin chào");
    }
}</code></pre>
<p>Biến cục bộ trong <code>doGet</code> thuộc về request đang xử lý; field của Servlet có thể được nhiều thread cùng nhìn thấy. Nếu cần trạng thái dùng chung, phải thiết kế đồng bộ và có vòng đời rõ ràng.</p>
<h2>4. Thực hành</h2>
<ol><li>Tạo Servlet có mapping <code>/lifecycle</code> và ghi log ở constructor, <code>init</code>, <code>doGet</code>, <code>destroy</code>.</li><li>Deploy ứng dụng và gửi nhiều request; quan sát <code>doGet</code> chạy nhiều lần nhưng <code>init</code> không chạy lại cho từng request.</li><li>Undeploy ứng dụng bình thường, quan sát log <code>destroy</code>.</li><li>Thử đặt biến đếm mutable ở field, sau đó giải thích rủi ro race condition.</li></ol>
<p><strong>Câu hỏi tự kiểm tra:</strong> Vì sao không nên lưu tên người dùng hiện tại vào field của Servlet?</p>
$lesson3$,
        'https://www.youtube.com/embed/RJYxr7ThD00'
    ),
    (
        4,
        'Thiết kế cơ sở dữ liệu quan hệ với PostgreSQL',
        'Chương 1: Mô hình thực thể liên kết (ERD) và Chuẩn hóa',
        'Bài 1.1: Các khái niệm cơ bản trong sơ đồ ERD',
        $lesson4$
<h2>Mục tiêu bài học</h2>
<p>Sau bài học, bạn có thể xác định entity, attribute, primary key, foreign key và cardinality; chuyển một ERD đơn giản thành bảng quan hệ; giải thích mục đích của chuẩn hóa đến 3NF.</p>
<h2>1. Thành phần của ERD</h2>
<p>Entity biểu diễn một loại đối tượng cần lưu, ví dụ <code>Student</code>, <code>Course</code> hoặc <code>Registration</code>. Attribute là thuộc tính của entity. Primary key nhận diện duy nhất mỗi hàng; foreign key liên kết hàng với bảng khác. Relationship mô tả quan hệ giữa entity, thường có cardinality 1–1, 1–n hoặc n–n.</p>
<p>Ví dụ một học viên có thể đăng ký nhiều khóa học và một khóa học có nhiều học viên. Đây là quan hệ n–n, thường được tách thành entity liên kết <code>Registration</code> với hai foreign key <code>student_id</code> và <code>course_id</code>. Bảng liên kết có thể mang thêm thuộc tính như ngày đăng ký và trạng thái.</p>
<h2>2. Từ ERD sang bảng</h2>
<p>Mỗi entity chính trở thành một bảng; thuộc tính đơn trở thành cột; primary key và foreign key thể hiện định danh và quan hệ. Với quan hệ 1–n, foreign key thường đặt ở phía n. Với quan hệ n–n, tạo bảng trung gian. Ràng buộc <code>NOT NULL</code>, <code>UNIQUE</code> và <code>FOREIGN KEY</code> giúp database bảo vệ tính hợp lệ thay vì chỉ dựa vào giao diện.</p>
<h2>3. Chuẩn hóa cơ bản</h2>
<ul><li>1NF: mỗi ô chứa một giá trị đơn, không nhồi danh sách lặp trong một cột.</li><li>2NF: đạt 1NF và thuộc tính không khóa phụ thuộc đầy đủ vào toàn bộ khóa chính, đặc biệt khi khóa ghép.</li><li>3NF: đạt 2NF và loại bỏ phụ thuộc bắc cầu giữa thuộc tính không khóa.</li></ul>
<p>Chuẩn hóa giảm dữ liệu lặp và các lỗi cập nhật/chèn/xóa. Không nên tách bảng máy móc: hãy dựa vào phụ thuộc dữ liệu và truy vấn thực tế, đồng thời giữ ràng buộc rõ ràng.</p>
<h2>4. Ví dụ và thực hành</h2>
<p>Với bảng đăng ký, khóa chính có thể là <code>registration_id</code>; <code>student_id</code> tham chiếu học viên; <code>course_id</code> tham chiếu khóa học. Thêm ràng buộc <code>UNIQUE(student_id, course_id)</code> nếu một học viên chỉ được có một bản ghi đăng ký cho mỗi khóa.</p>
<ol><li>Vẽ ERD gồm Student, Course và Registration.</li><li>Đánh dấu PK, FK và cardinality.</li><li>Viết các bảng PostgreSQL với kiểu dữ liệu, <code>NOT NULL</code>, FK và unique constraint.</li><li>Thử chèn registration với một FK không tồn tại và quan sát database từ chối.</li></ol>
<p><strong>Câu hỏi tự kiểm tra:</strong> Vì sao không lưu nhiều course ID trong một cột của Student? Ràng buộc nào ngăn đăng ký trùng?</p>
$lesson4$,
        'https://www.youtube.com/embed/bcU4f2RVjJU'
    )
) AS seed(lesson_id, course_title, module_title, lesson_title, content, video_url)
JOIN course AS course ON course.title = seed.course_title
JOIN module AS module ON module.course_id = course.course_id
    AND module.title = seed.module_title
WHERE lesson.lesson_id = seed.lesson_id
  AND lesson.course_id = course.course_id
  AND lesson.module_id = module.module_id
  AND lesson.title = seed.lesson_title
  AND (
      NULLIF(BTRIM(lesson.content), '') IS NULL
      OR NULLIF(BTRIM(lesson.video_url), '') IS NULL
  );

COMMIT;
