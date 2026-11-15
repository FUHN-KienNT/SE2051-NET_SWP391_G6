--------------------------------------------------------------------------------
-- COURSE IMAGE URL
-- Apply after public_course_migration.sql.
--------------------------------------------------------------------------------
BEGIN;

ALTER TABLE course
    ADD COLUMN IF NOT EXISTS url_image VARCHAR(500),
    ADD COLUMN IF NOT EXISTS thumbnail_data BYTEA,
    ADD COLUMN IF NOT EXISTS thumbnail_type VARCHAR(50);

-- Keep existing custom images. Backfill the new column from the current thumbnail.
UPDATE course
SET url_image = thumbnail
WHERE NULLIF(BTRIM(url_image), '') IS NULL
  AND NULLIF(BTRIM(thumbnail), '') IS NOT NULL;

-- Assign defaults to the known demo courses by title, never by generated IDs.
UPDATE course AS course
SET thumbnail = COALESCE(NULLIF(BTRIM(course.thumbnail), ''), demo.image_path),
    url_image = COALESCE(NULLIF(BTRIM(course.url_image), ''), demo.image_path)
FROM (
    VALUES
        ('Xây dựng ứng dụng Web với Java Servlet & JSP', 'assets/images/courses/java-web.jpg'),
        ('Thiết kế cơ sở dữ liệu quan hệ với PostgreSQL', 'assets/images/courses/postgresql.jpg'),
        ('Lập trình RESTful API với Spring Boot & Hibernate', 'assets/images/courses/spring-boot.jpg'),
        ('Tối ưu hóa truy vấn và Indexing trong PostgreSQL', 'assets/images/courses/postgresql-optimize.jpg'),
        ('Thuật toán và Cấu trúc dữ liệu nâng cao', 'assets/images/courses/algorithms.jpg'),
        ('Nhập môn Trí tuệ nhân tạo và Machine Learning với Python', 'assets/images/courses/ai-ml.jpg'),
        ('DevOps thực chiến: Docker, CI/CD và Kubernetes cơ bản', 'assets/images/courses/java-cicd.jpg'),
        ('Lập trình Java cơ bản cho người mới bắt đầu', 'assets/images/courses/java-basic.jpg'),
        ('Quản trị và sao lưu phục hồi cơ sở dữ liệu doanh nghiệp', 'assets/images/courses/db-admin.jpg'),
        ('Xây dựng RESTful API chuẩn Enterprise với Jakarta EE', 'assets/images/courses/jakarta-ee.jpg')
) AS demo(title, image_path)
WHERE LOWER(BTRIM(course.title)) = LOWER(BTRIM(demo.title));

COMMIT;
