package com.lms.dto;

/**
 * DTO cho danh sách "Khóa học của tôi" phía Student.
 * Chứa đủ thông tin hiển thị trên card: tiến độ, trạng thái, bài học gần nhất.
 * Sau này có thể map từ JOIN giữa Registration, Course, LessonProgress.
 */
public class StudentCourseDTO {

    private long courseId;
    private String title;
    private String thumbnail;
    private String expertName;
    private String categoryName;
    private int totalLessons;
    private int completedLessons;
    private int progressPercent;
    /** Trạng thái: "Đang học", "Chưa bắt đầu", "Đã hoàn thành" */
    private String status;
    /** ID bài học gần nhất (dùng để điều hướng "Tiếp tục học") */
    private Long lastLessonId;
    /** Tiêu đề bài học gần nhất */
    private String lastLessonTitle;

    public StudentCourseDTO() {
    }

    // ── Getters & Setters ──

    public long getCourseId() {
        return courseId;
    }

    public void setCourseId(long courseId) {
        this.courseId = courseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public String getExpertName() {
        return expertName;
    }

    public void setExpertName(String expertName) {
        this.expertName = expertName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public int getTotalLessons() {
        return totalLessons;
    }

    public void setTotalLessons(int totalLessons) {
        this.totalLessons = totalLessons;
    }

    public int getCompletedLessons() {
        return completedLessons;
    }

    public void setCompletedLessons(int completedLessons) {
        this.completedLessons = completedLessons;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(int progressPercent) {
        this.progressPercent = progressPercent;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getLastLessonId() {
        return lastLessonId;
    }

    public void setLastLessonId(Long lastLessonId) {
        this.lastLessonId = lastLessonId;
    }

    public String getLastLessonTitle() {
        return lastLessonTitle;
    }

    public void setLastLessonTitle(String lastLessonTitle) {
        this.lastLessonTitle = lastLessonTitle;
    }
}
