--------------------------------------------------------------------------------
-- COURSE URL IMAGE MIGRATION
-- Adds a dedicated image URL/path for course cards on the public homepage.
-- Run after public_course_migration.sql.
--------------------------------------------------------------------------------

ALTER TABLE course
    ADD COLUMN IF NOT EXISTS url_image VARCHAR(500);

-- Keep existing course images visible after the new column is introduced.
UPDATE course
SET url_image = thumbnail
WHERE url_image IS NULL
  AND NULLIF(BTRIM(thumbnail), '') IS NOT NULL;

-- Assign high quality thumbnails and image URLs for all remaining courses
UPDATE course SET thumbnail = 'assets/images/courses/spring-boot.jpg', url_image = 'assets/images/courses/spring-boot.jpg' WHERE course_id = 3 AND (url_image IS NULL OR url_image = '');
UPDATE course SET thumbnail = 'assets/images/courses/react-redux.jpg', url_image = 'assets/images/courses/react-redux.jpg' WHERE course_id = 4 AND (url_image IS NULL OR url_image = '');
UPDATE course SET thumbnail = 'assets/images/courses/postgresql-optimize.jpg', url_image = 'assets/images/courses/postgresql-optimize.jpg' WHERE course_id = 5 AND (url_image IS NULL OR url_image = '');
UPDATE course SET thumbnail = 'assets/images/courses/jakarta-ee.jpg', url_image = 'assets/images/courses/jakarta-ee.jpg' WHERE course_id = 6 AND (url_image IS NULL OR url_image = '');
UPDATE course SET thumbnail = 'assets/images/courses/flutter-mobile.jpg', url_image = 'assets/images/courses/flutter-mobile.jpg' WHERE course_id = 7 AND (url_image IS NULL OR url_image = '');
UPDATE course SET thumbnail = 'assets/images/courses/java-cicd.jpg', url_image = 'assets/images/courses/java-cicd.jpg' WHERE course_id = 8 AND (url_image IS NULL OR url_image = '');
UPDATE course SET thumbnail = 'assets/images/courses/ai-ml.jpg', url_image = 'assets/images/courses/ai-ml.jpg' WHERE course_id = 9 AND (url_image IS NULL OR url_image = '');
UPDATE course SET thumbnail = 'assets/images/courses/algorithms.jpg', url_image = 'assets/images/courses/algorithms.jpg' WHERE course_id = 10 AND (url_image IS NULL OR url_image = '');
UPDATE course SET thumbnail = 'assets/images/courses/spring-boot.jpg', url_image = 'assets/images/courses/spring-boot.jpg' WHERE course_id = 11 AND (url_image IS NULL OR url_image = '');
UPDATE course SET thumbnail = 'assets/images/courses/db-admin.jpg', url_image = 'assets/images/courses/db-admin.jpg' WHERE course_id = 12 AND (url_image IS NULL OR url_image = '');
UPDATE course SET thumbnail = 'assets/images/courses/flutter-mobile.jpg', url_image = 'assets/images/courses/flutter-mobile.jpg' WHERE course_id = 21 AND (url_image IS NULL OR url_image = '');
