--------------------------------------------------------------------------------
-- Checkout / Registration migration
-- Chạy trên PostgreSQL sau learningmanagement.sql
--------------------------------------------------------------------------------

-- 1) Giá khóa học
ALTER TABLE course
    ADD COLUMN IF NOT EXISTS price NUMERIC(12, 2) NOT NULL DEFAULT 0;

-- 2) Cho phép trạng thái chờ thanh toán
ALTER TABLE registration DROP CONSTRAINT IF EXISTS ck_registration_status;
ALTER TABLE registration
    ADD CONSTRAINT ck_registration_status
    CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED', 'EXPIRED', 'PENDING_PAYMENT'));

-- 3) Seed giá mẫu (đổi số cho phù hợp)
UPDATE course SET price = 499000 WHERE course_id = 1;
UPDATE course SET price = 399000 WHERE course_id = 2;
-- Các khóa khác giữ 0 = miễn phí (đăng ký thẳng từ Detail)

COMMENT ON COLUMN course.price IS 'Học phí (VND). 0 = miễn phí, đăng ký thẳng ACTIVE từ Detail';