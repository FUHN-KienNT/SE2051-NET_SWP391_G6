--------------------------------------------------------------------------------
-- PUBLIC COURSE MIGRATION
-- Bổ sung cột cho Public Course List / Detail
-- Chạy SAU learningmanagement.sql
--------------------------------------------------------------------------------

ALTER TABLE course
    ADD COLUMN IF NOT EXISTS description         TEXT,
    ADD COLUMN IF NOT EXISTS thumbnail           VARCHAR(500),
    ADD COLUMN IF NOT EXISTS duration_hours      INT DEFAULT 0,
    ADD COLUMN IF NOT EXISTS learning_objectives TEXT,
    ADD COLUMN IF NOT EXISTS target_audience     TEXT;

CREATE INDEX IF NOT EXISTS idx_course_status ON course(status);

--------------------------------------------------------------------------------
-- Cập nhật 2 khóa học mẫu sẵn có
--------------------------------------------------------------------------------
UPDATE course SET
    description = 'Học cách xây dựng ứng dụng web MVC với Jakarta Servlet, JSP và Bootstrap. Nắm vững Servlet Lifecycle, Session, Cookie, Filter và tích hợp PostgreSQL.',
    thumbnail = 'assets/images/courses/java-web.jpg',
    duration_hours = 45,
    learning_objectives = E'Nắm vững kiến trúc MVC và Servlet Lifecycle\nXử lý Request/Response, Session, Cookie, Filter\nDùng JSTL và tích hợp PostgreSQL vào dự án thực chiến',
    target_audience = E'Sinh viên CNTT muốn làm Web Java\nLập trình viên mới bắt đầu Backend\nNgười đã biết Java cơ bản'
WHERE course_id = 1;

UPDATE course SET
    description = 'Thiết kế lược đồ quan hệ chuẩn hóa 3NF, truy vấn SQL tối ưu, Indexing và quản lý transaction trong PostgreSQL.',
    thumbnail = 'assets/images/courses/postgresql.jpg',
    duration_hours = 30,
    learning_objectives = E'Thiết kế ERD và chuẩn hóa 3NF\nViết truy vấn SQL tối ưu và dùng Index\nQuản lý transaction và khóa',
    target_audience = E'Sinh viên học Cơ sở dữ liệu\nBackend developer cần vững SQL\nDBA mới vào nghề'
WHERE course_id = 2;

--------------------------------------------------------------------------------
-- Thêm thêm khóa PUBLISHED để test phân trang (PAGE_SIZE = 6)
-- created_by = 3 (Expert Instructor), category_id 5..8
--------------------------------------------------------------------------------
INSERT INTO course (category_id, title, status, created_by, description, thumbnail, duration_hours, learning_objectives, target_audience)
VALUES
(5, 'Lập trình RESTful API với Spring Boot & Hibernate', 'PUBLISHED', 3,
 'Xây dựng Backend chuẩn RESTful API, bảo mật Spring Security, JWT và tích hợp Hibernate/JPA.',
 'assets/images/courses/spring-boot.jpg', 40,
 E'Xây dựng RESTful API với Spring Boot\nBảo mật bằng Spring Security và JWT\nDùng Hibernate/JPA map entity',
 E'Lập trình viên Java Web\nSinh viên muốn học Spring\nBackend developer chuyển sang Spring'),

(6, 'Tối ưu hóa truy vấn và Indexing trong PostgreSQL', 'PUBLISHED', 3,
 'Phân tích plan, chọn index phù hợp, tối ưu JOIN và tránh N+1 trong PostgreSQL.',
 'assets/images/courses/postgresql-optimize.jpg', 25,
 E'Đọc và phân tích EXPLAIN ANALYZE\nThiết kế index hiệu quả\nTối ưu JOIN và subquery',
 E'Developer làm việc nhiều với SQL\nDBA / Backend cần tối ưu performance'),

(7, 'Thuật toán và Cấu trúc dữ liệu nâng cao', 'PUBLISHED', 3,
 'Luyện tư duy độ phức tạp, cây cân bằng, đồ thị và các thuật toán kinh điển.',
 'assets/images/courses/algorithms.jpg', 35,
 E'Phân tích độ phức tạp thuật toán\nCây nhị phân, AVL, Heap\nĐồ thị: BFS, DFS, Dijkstra',
 E'Sinh viên chuẩn bị phỏng vấn\nNgười học Khoa học máy tính\nCompetitive programming cơ bản'),

(8, 'Nhập môn Trí tuệ nhân tạo và Machine Learning với Python', 'PUBLISHED', 3,
 'Làm quen ML pipeline, scikit-learn, và các mô hình supervised cơ bản.',
 'assets/images/courses/ai-ml.jpg', 40,
 E'Hiểu pipeline ML từ data đến model\nDùng scikit-learn cho classification/regression\nĐánh giá model bằng metric cơ bản',
 E'Sinh viên muốn vào AI/ML\nDeveloper biết Python cơ bản\nNgười chuyển hướng Data Science'),

(5, 'DevOps thực chiến: Docker, CI/CD và Kubernetes cơ bản', 'PUBLISHED', 3,
 'Đóng gói ứng dụng Java bằng Docker, thiết lập CI/CD và deploy lên Kubernetes cơ bản.',
 'assets/images/courses/java-cicd.jpg', 32,
 E'Viết Dockerfile cho ứng dụng Java\nThiết lập pipeline CI/CD\nDeploy cơ bản lên Kubernetes',
 E'Developer muốn làm DevOps\nSinh viên học vận hành hệ thống\nTeam nhỏ cần tự deploy'),

(7, 'Lập trình Java cơ bản cho người mới bắt đầu', 'PUBLISHED', 3,
 'Nền tảng cú pháp Java, OOP, xử lý ngoại lệ và lập trình hướng đối tượng.',
 'assets/images/courses/java-basic.jpg', 28,
 E'Nắm cú pháp và kiểu dữ liệu Java\n4 tính chất OOP\nXử lý exception và collection cơ bản',
 E'Người mới học lập trình\nSinh viên năm nhất CNTT\nChuyển nghề sang Java'),

(6, 'Quản trị và sao lưu phục hồi cơ sở dữ liệu doanh nghiệp', 'PUBLISHED', 3,
 'Backup/restore, role/permission, monitoring cơ bản trên PostgreSQL môi trường production.',
 'assets/images/courses/db-admin.jpg', 22,
 E'Thiết kế chiến lược backup\nPhân quyền user/role an toàn\nTheo dõi health database cơ bản',
 E'DBA mới\nBackend chịu trách nhiệm DB\nSysadmin kiêm database'),

(5, 'Xây dựng RESTful API chuẩn Enterprise với Jakarta EE', 'PUBLISHED', 3,
 'JAX-RS, CDI, JPA trong Jakarta EE; triển khai API chuẩn doanh nghiệp.',
 'assets/images/courses/jakarta-ee.jpg', 36,
 E'Xây API với JAX-RS\nDùng CDI và JPA\nÁp dụng pattern enterprise cơ bản',
 E'Developer Jakarta EE / Java EE\nTeam enterprise Java\nSinh viên học Java nâng cao');