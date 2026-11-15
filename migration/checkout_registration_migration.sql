--------------------------------------------------------------------------------
-- Checkout / Registration migration
-- Chạy trên PostgreSQL sau learningmanagement.sql
--------------------------------------------------------------------------------
BEGIN;

-- 1) Giá khóa học
ALTER TABLE course
    ADD COLUMN IF NOT EXISTS price NUMERIC(12, 2) NOT NULL DEFAULT 0;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'ck_course_price_nonnegative'
          AND conrelid = 'course'::regclass
    ) THEN
        ALTER TABLE course
            ADD CONSTRAINT ck_course_price_nonnegative CHECK (price >= 0);
    END IF;
END $$;

-- 2) Cho phép trạng thái chờ thanh toán
ALTER TABLE registration DROP CONSTRAINT IF EXISTS ck_registration_status;
ALTER TABLE registration
    ADD CONSTRAINT ck_registration_status
    CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED', 'EXPIRED', 'PENDING_PAYMENT'));

-- 3) Fill initial demo prices without overwriting admin changes.
UPDATE course
SET price = 499000
WHERE title = 'Xây dựng ứng dụng Web với Java Servlet & JSP' AND price = 0;
UPDATE course
SET price = 399000
WHERE title = 'Thiết kế cơ sở dữ liệu quan hệ với PostgreSQL' AND price = 0;
-- Các khóa khác giữ 0 = miễn phí (đăng ký thẳng từ Detail)

COMMENT ON COLUMN course.price IS 'Học phí (VND). 0 = miễn phí, đăng ký thẳng ACTIVE từ Detail';

COMMIT;
