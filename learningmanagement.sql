--------------------------------------------------------------------------------
-- DATABASE SCHEMA: LEARNING MANAGEMENT SYSTEM (LMS)
-- Target RDBMS : PostgreSQL 14+
-- Standard     : Chuẩn 100% theo sơ đồ ERD & Nghiệp vụ hệ thống LMS
-- Mapping      : Khớp chính xác với 14 Models Java (package com.lms.model)
--------------------------------------------------------------------------------

--------------------------------------------------------------------------------
-- 0. DỌN DẸP BẢNG CŨ (CLEANUP CẢ BẢNG MỚI LẪN BẢNG CŨ NẾU TỒN TẠI)
--------------------------------------------------------------------------------
DROP VIEW IF EXISTS users CASCADE;

DROP TABLE IF EXISTS quiz_answer CASCADE;
DROP TABLE IF EXISTS quiz_attempt CASCADE;
DROP TABLE IF EXISTS answer_option CASCADE;
DROP TABLE IF EXISTS question CASCADE;
DROP TABLE IF EXISTS quiz_module CASCADE;
DROP TABLE IF EXISTS quiz CASCADE;
DROP TABLE IF EXISTS lesson_progress CASCADE;
DROP TABLE IF EXISTS lesson CASCADE;
DROP TABLE IF EXISTS module CASCADE;
DROP TABLE IF EXISTS registration CASCADE;
DROP TABLE IF EXISTS course CASCADE;
DROP TABLE IF EXISTS category CASCADE;
DROP TABLE IF EXISTS "user" CASCADE;
DROP TABLE IF EXISTS role CASCADE;

-- Dọn dẹp các bảng PascalCase từ phiên bản cũ (nếu có)
DROP TABLE IF EXISTS Notifications CASCADE;
DROP TABLE IF EXISTS QuizAnswers CASCADE;
DROP TABLE IF EXISTS QuizQuestions CASCADE;
DROP TABLE IF EXISTS QuizAttempts CASCADE;
DROP TABLE IF EXISTS AnswerOptions CASCADE;
DROP TABLE IF EXISTS Questions CASCADE;
DROP TABLE IF EXISTS QuizModules CASCADE;
DROP TABLE IF EXISTS Quizzes CASCADE;
DROP TABLE IF EXISTS LessonProgress CASCADE;
DROP TABLE IF EXISTS Lessons CASCADE;
DROP TABLE IF EXISTS Modules CASCADE;
DROP TABLE IF EXISTS Registrations CASCADE;
DROP TABLE IF EXISTS CourseExperts CASCADE;
DROP TABLE IF EXISTS Courses CASCADE;
DROP TABLE IF EXISTS Users CASCADE;
DROP TABLE IF EXISTS Roles CASCADE;

--------------------------------------------------------------------------------
-- 1. ROLE (Bảng vai trò người dùng trong hệ thống)
-- Khớp Model: com.lms.model.Role
--------------------------------------------------------------------------------
CREATE TABLE role
(
    role_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE
);

--------------------------------------------------------------------------------
-- 2. USER (Bảng tài khoản người dùng)
-- Khớp Model: com.lms.model.User (cột password, status, role_id, full_name, email)
--------------------------------------------------------------------------------
CREATE TABLE "user"
(
    user_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    role_id   INT          NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email     VARCHAR(255) NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    status    VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT fk_user_role
        FOREIGN KEY (role_id)
        REFERENCES role (role_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT ck_user_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'LOCKED'))
);

--------------------------------------------------------------------------------
-- 2.1. EMAIL VERIFICATION TOKEN (Mã kích hoạt email, chỉ lưu SHA-256 hash)
--------------------------------------------------------------------------------
CREATE TABLE email_verification_token
(
    token_hash CHAR(64) PRIMARY KEY,
    user_id    INT         NOT NULL REFERENCES "user" (user_id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    used_at    TIMESTAMPTZ,
    failed_attempts SMALLINT NOT NULL DEFAULT 0,
    CONSTRAINT ck_email_verification_attempts CHECK (failed_attempts BETWEEN 0 AND 5)
);

CREATE INDEX ix_email_verification_token_user_created
    ON email_verification_token (user_id, created_at DESC);

-- View hỗ trợ truy vấn không phân biệt hoa thường hoặc tương thích ngược
CREATE OR REPLACE VIEW users AS 
SELECT user_id, role_id, full_name, email, password, status 
FROM "user";

--------------------------------------------------------------------------------
-- 3. CATEGORY (Bảng danh mục khóa học)
-- Khớp Model: com.lms.model.Category
--------------------------------------------------------------------------------
CREATE TABLE category
(
    category_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE
);

--------------------------------------------------------------------------------
-- 4. COURSE (Bảng thông tin khóa học)
-- Khớp Model: com.lms.model.Course (course_id, category_id, title, status, created_by)
--------------------------------------------------------------------------------
CREATE TABLE course
(
    course_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category_id INT          NOT NULL,
    title       VARCHAR(200) NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    created_by  INT          NOT NULL,

    CONSTRAINT fk_course_category
        FOREIGN KEY (category_id)
        REFERENCES category (category_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_course_creator
        FOREIGN KEY (created_by)
        REFERENCES "user" (user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT ck_course_status
        CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED', 'INACTIVE'))
);

--------------------------------------------------------------------------------
-- 5. MODULE (Bảng chương/học phần trong khóa học)
-- Khớp Model: com.lms.model.CourseModule
--------------------------------------------------------------------------------
CREATE TABLE module
(
    module_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id   INT          NOT NULL,
    title       VARCHAR(200) NOT NULL,
    order_index INT          NOT NULL DEFAULT 1,

    CONSTRAINT fk_module_course
        FOREIGN KEY (course_id)
        REFERENCES course (course_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT uq_module_course_order
        UNIQUE (course_id, order_index)
);

--------------------------------------------------------------------------------
-- 6. LESSON (Bảng bài học)
-- Khớp Model: com.lms.model.Lesson (lesson_id, module_id, course_id, title, order_index)
--------------------------------------------------------------------------------
CREATE TABLE lesson
(
    lesson_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    module_id   INT          NOT NULL,
    course_id   INT          NOT NULL,
    title       VARCHAR(200) NOT NULL,
    order_index INT          NOT NULL DEFAULT 1,

    CONSTRAINT fk_lesson_module
        FOREIGN KEY (module_id)
        REFERENCES module (module_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_lesson_course
        FOREIGN KEY (course_id)
        REFERENCES course (course_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT uq_lesson_module_order
        UNIQUE (module_id, order_index)
);

--------------------------------------------------------------------------------
-- 7. REGISTRATION (Bảng ghi danh / đăng ký khóa học của học viên)
-- Khớp Model: com.lms.model.Registration
--------------------------------------------------------------------------------
CREATE TABLE registration
(
    registration_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id         INT         NOT NULL,
    course_id       INT         NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    enrolled_at     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_registration_user
        FOREIGN KEY (user_id)
        REFERENCES "user" (user_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_registration_course
        FOREIGN KEY (course_id)
        REFERENCES course (course_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT uq_registration_user_course
        UNIQUE (user_id, course_id),

    CONSTRAINT ck_registration_status
        CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED', 'EXPIRED'))
);

--------------------------------------------------------------------------------
-- 8. LESSON PROGRESS (Bảng theo dõi tiến độ bài học của học viên)
-- Khớp Model: com.lms.model.LessonProgress (progress_id, user_id, lesson_id, status, completed_at)
--------------------------------------------------------------------------------
CREATE TABLE lesson_progress
(
    progress_id  INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      INT         NOT NULL,
    lesson_id    INT         NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    completed_at TIMESTAMP   NULL,

    CONSTRAINT fk_progress_user
        FOREIGN KEY (user_id)
        REFERENCES "user" (user_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_progress_lesson
        FOREIGN KEY (lesson_id)
        REFERENCES lesson (lesson_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT uq_progress_user_lesson
        UNIQUE (user_id, lesson_id),

    CONSTRAINT ck_progress_status
        CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED'))
);

--------------------------------------------------------------------------------
-- 9. QUIZ (Bảng bài kiểm tra/trắc nghiệm của khóa học)
-- Khớp Model: com.lms.model.Quiz (quiz_id, course_id, title, pass_score)
--------------------------------------------------------------------------------
CREATE TABLE quiz
(
    quiz_id    INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id  INT          NOT NULL,
    title      VARCHAR(200) NOT NULL,
    pass_score INT          NOT NULL DEFAULT 50,

    CONSTRAINT fk_quiz_course
        FOREIGN KEY (course_id)
        REFERENCES course (course_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT ck_quiz_pass_score
        CHECK (pass_score >= 0 AND pass_score <= 100)
);

--------------------------------------------------------------------------------
-- 10. QUIZ MODULE (Bảng liên kết bài kiểm tra với các chương)
-- Khớp Model: com.lms.model.QuizModule (quiz_id, module_id)
--------------------------------------------------------------------------------
CREATE TABLE quiz_module
(
    quiz_id   INT NOT NULL,
    module_id INT NOT NULL,

    PRIMARY KEY (quiz_id, module_id),

    CONSTRAINT fk_quiz_module_quiz
        FOREIGN KEY (quiz_id)
        REFERENCES quiz (quiz_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_quiz_module_module
        FOREIGN KEY (module_id)
        REFERENCES module (module_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

--------------------------------------------------------------------------------
-- 11. QUESTION (Bảng ngân hàng câu hỏi thuộc module)
-- Khớp Model: com.lms.model.Question (question_id, module_id, content, type)
--------------------------------------------------------------------------------
CREATE TABLE question
(
    question_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    module_id   INT         NOT NULL,
    content     TEXT        NOT NULL,
    type        VARCHAR(30) NOT NULL DEFAULT 'SINGLE_CHOICE',

    CONSTRAINT fk_question_module
        FOREIGN KEY (module_id)
        REFERENCES module (module_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT ck_question_type
        CHECK (type IN ('SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE', 'TEXT'))
);

--------------------------------------------------------------------------------
-- 12. ANSWER OPTION (Bảng các lựa chọn đáp án cho từng câu hỏi)
-- Khớp Model: com.lms.model.AnswerOption (option_id, question_id, content, is_correct)
--------------------------------------------------------------------------------
CREATE TABLE answer_option
(
    option_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    question_id INT     NOT NULL,
    content     TEXT    NOT NULL,
    is_correct  BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_option_question
        FOREIGN KEY (question_id)
        REFERENCES question (question_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

--------------------------------------------------------------------------------
-- 13. QUIZ ATTEMPT (Bảng lượt làm bài thi của học viên)
-- Khớp Model: com.lms.model.QuizAttempt (attempt_id, user_id, quiz_id, score, submitted_at)
--------------------------------------------------------------------------------
CREATE TABLE quiz_attempt
(
    attempt_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      INT       NOT NULL,
    quiz_id      INT       NOT NULL,
    score        INT       NULL DEFAULT 0,
    submitted_at TIMESTAMP NULL,

    CONSTRAINT fk_attempt_user
        FOREIGN KEY (user_id)
        REFERENCES "user" (user_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_attempt_quiz
        FOREIGN KEY (quiz_id)
        REFERENCES quiz (quiz_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT ck_attempt_score
        CHECK (score IS NULL OR (score >= 0 AND score <= 100))
);

--------------------------------------------------------------------------------
-- 14. QUIZ ANSWER (Bảng câu trả lời chi tiết của học viên trong mỗi lần thi)
-- Khớp Model: com.lms.model.QuizAnswer (id, attempt_id, question_id, option_id, is_correct)
--------------------------------------------------------------------------------
CREATE TABLE quiz_answer
(
    id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    attempt_id  INT     NOT NULL,
    question_id INT     NOT NULL,
    option_id   INT     NULL,
    is_correct  BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_quiz_answer_attempt
        FOREIGN KEY (attempt_id)
        REFERENCES quiz_attempt (attempt_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_quiz_answer_question
        FOREIGN KEY (question_id)
        REFERENCES question (question_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_quiz_answer_option
        FOREIGN KEY (option_id)
        REFERENCES answer_option (option_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
);

--------------------------------------------------------------------------------
-- 15. CHỈ MỤC TỐI ƯU HIỆU NĂNG TRUY VẤN (INDEXES)
--------------------------------------------------------------------------------
CREATE INDEX idx_user_role ON "user"(role_id);
CREATE INDEX idx_course_category ON course(category_id);
CREATE INDEX idx_course_creator ON course(created_by);
CREATE INDEX idx_module_course ON module(course_id);
CREATE INDEX idx_lesson_module ON lesson(module_id);
CREATE INDEX idx_lesson_course ON lesson(course_id);
CREATE INDEX idx_registration_user ON registration(user_id);
CREATE INDEX idx_registration_course ON registration(course_id);
CREATE INDEX idx_lesson_progress_user ON lesson_progress(user_id);
CREATE INDEX idx_lesson_progress_lesson ON lesson_progress(lesson_id);
CREATE INDEX idx_quiz_course ON quiz(course_id);
CREATE INDEX idx_question_module ON question(module_id);
CREATE INDEX idx_answer_option_question ON answer_option(question_id);
CREATE INDEX idx_quiz_attempt_user ON quiz_attempt(user_id);
CREATE INDEX idx_quiz_attempt_quiz ON quiz_attempt(quiz_id);
CREATE INDEX idx_quiz_answer_attempt ON quiz_answer(attempt_id);

--------------------------------------------------------------------------------
-- 16. DỮ LIỆU KHỞI TẠO MẪU (SEED DATA SẴN SÀNG CHẠY HỆ THỐNG)
--------------------------------------------------------------------------------

-- 16.1. Roles (Đúng 4 vai trò chuẩn theo com.lms.model.User: 1-ADMIN, 2-MANAGER, 3-EXPERT, 4-STUDENT)
INSERT INTO role (role_name) VALUES
('ADMIN'),
('MANAGER'),
('EXPERT'),
('STUDENT');

-- 16.2. Users mẫu (Mật khẩu text mẫu để kiểm thử đăng nhập)
INSERT INTO "user" (role_id, full_name, email, password, status) VALUES
(1, 'Administrator', 'admin@lms.com', 'admin123', 'ACTIVE'),
(2, 'Course Manager', 'manager@lms.com', 'manager123', 'ACTIVE'),
(3, 'Expert Instructor', 'expert@lms.com', 'expert123', 'ACTIVE'),
(4, 'Tris Student', 'student@lms.com', 'student123', 'ACTIVE');

-- 16.3. Categories mẫu
INSERT INTO category (name) VALUES
('Lập trình Web'),
('Cơ sở dữ liệu'),
('Khoa học máy tính'),
('Trí tuệ nhân tạo');

-- 16.4. Courses mẫu
INSERT INTO course (category_id, title, status, created_by) VALUES
(1, 'Xây dựng ứng dụng Web với Java Servlet & JSP', 'PUBLISHED', 3),
(2, 'Thiết kế cơ sở dữ liệu quan hệ với PostgreSQL', 'PUBLISHED', 3);

-- 16.5. Modules mẫu
INSERT INTO module (course_id, title, order_index) VALUES
(1, 'Chương 1: Tổng quan kiến trúc Web & HTTP Protocol', 1),
(1, 'Chương 2: Servlet, Request/Response và Session', 2),
(2, 'Chương 1: Mô hình thực thể liên kết (ERD) và Chuẩn hóa', 1);

-- 16.6. Lessons mẫu
INSERT INTO lesson (module_id, course_id, title, order_index) VALUES
(1, 1, 'Bài 1.1: Giới thiệu giao thức HTTP và Client-Server', 1),
(1, 1, 'Bài 1.2: Cài đặt môi trường Apache Tomcat', 2),
(2, 1, 'Bài 2.1: Vòng đời của Servlet (Servlet Lifecycle)', 1),
(3, 2, 'Bài 1.1: Các khái niệm cơ bản trong sơ đồ ERD', 1);

-- 16.7. Registrations mẫu (Học viên Tris đăng ký học khóa Java Web)
INSERT INTO registration (user_id, course_id, status) VALUES
(4, 1, 'ACTIVE'),
(4, 2, 'ACTIVE');

-- 16.8. Lesson Progress mẫu (Đánh dấu tiến độ học tập)
INSERT INTO lesson_progress (user_id, lesson_id, status, completed_at) VALUES
(4, 1, 'COMPLETED', CURRENT_TIMESTAMP),
(4, 2, 'IN_PROGRESS', NULL);

-- 16.9. Quizzes mẫu
INSERT INTO quiz (course_id, title, pass_score) VALUES
(1, 'Kiểm tra trắc nghiệm Chương 1: Kiến trúc Web', 70);

-- 16.10. Quiz Modules mẫu
INSERT INTO quiz_module (quiz_id, module_id) VALUES
(1, 1);

-- 16.11. Questions mẫu
INSERT INTO question (module_id, content, type) VALUES
(1, 'Phương thức HTTP nào sau đây thường được dùng để gửi thông tin biểu mẫu đăng nhập?', 'SINGLE_CHOICE'),
(1, 'Tomcat đóng vai trò là một Servlet Container, đúng hay sai?', 'TRUE_FALSE');

-- 16.12. Answer Options mẫu
INSERT INTO answer_option (question_id, content, is_correct) VALUES
(1, 'GET', FALSE),
(1, 'POST', TRUE),
(1, 'DELETE', FALSE),
(1, 'HEAD', FALSE),
(2, 'Đúng', TRUE),
(2, 'Sai', FALSE);

-- 16.13. Quiz Attempts mẫu
INSERT INTO quiz_attempt (user_id, quiz_id, score, submitted_at) VALUES
(4, 1, 100, CURRENT_TIMESTAMP);

-- 16.14. Quiz Answers mẫu
INSERT INTO quiz_answer (attempt_id, question_id, option_id, is_correct) VALUES
(1, 1, 2, TRUE),
(1, 2, 5, TRUE);
