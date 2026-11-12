package com.lms.model;

import java.util.ArrayList;
import java.util.List;

public class Course {

    private Long courseId;
    private Long categoryId;
    private String title;
    private String status;
    private Long createdBy;

    /* ── Các trường bổ sung cho Expert Dashboard ── */
    private String categoryName;
    private String thumbnail;
    private String urlImage;
    private int lessonCount;
    private int studentCount;
    private String createdDate;
    private String rejectionReason;

    /* ── Các trường bổ sung cho Student Dashboard ── */
    private String instructorName;
    private int progress;
    private int completedLessons;
    private int totalLessons;
    private double rating;
    private int reviewCount;
    private String description;
    private int durationHours;
    private String fullDescription;
    private String deliveryMode;
    private List<String> learningObjectives = new ArrayList<>();
    private List<String> targetAudience = new ArrayList<>();

    public Course() {
    }

    public Course(Long courseId, Long categoryId, String title, String status, Long createdBy) {
        this.courseId = courseId;
        this.categoryId = categoryId;
        this.title = title;
        this.status = status;
        this.createdBy = createdBy;
    }
// Thêm field + getter/setter (cùng nhóm field bổ sung)
    private double price; // VND, 0 = free

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    /**
     * true nếu học phí <= 0
     */
    public boolean isFree() {
        return price <= 0;
    }
    // ── Getters & Setters (các trường gốc) ──

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    // ── Getters & Setters (các trường bổ sung cho Dashboard) ──
    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public String getUrlImage() {
        return urlImage;
    }

    public void setUrlImage(String urlImage) {
        this.urlImage = urlImage;
    }

    public int getLessonCount() {
        return lessonCount;
    }

    public void setLessonCount(int lessonCount) {
        this.lessonCount = lessonCount;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    // ── Getters & Setters (các trường bổ sung cho Student) ──
    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public int getCompletedLessons() {
        return completedLessons;
    }

    public void setCompletedLessons(int completedLessons) {
        this.completedLessons = completedLessons;
    }

    public int getTotalLessons() {
        return totalLessons;
    }

    public void setTotalLessons(int totalLessons) {
        this.totalLessons = totalLessons;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(int durationHours) {
        this.durationHours = durationHours;
    }

    public String getFullDescription() {
        return fullDescription;
    }

    public void setFullDescription(String fullDescription) {
        this.fullDescription = fullDescription;
    }

    public String getDeliveryMode() {
        return deliveryMode;
    }

    public void setDeliveryMode(String deliveryMode) {
        this.deliveryMode = deliveryMode;
    }

    public List<String> getLearningObjectives() {
        return learningObjectives;
    }

    public void setLearningObjectives(List<String> learningObjectives) {
        this.learningObjectives = learningObjectives == null ? new ArrayList<>() : learningObjectives;
    }

    public List<String> getTargetAudience() {
        return targetAudience;
    }

    public void setTargetAudience(List<String> targetAudience) {
        this.targetAudience = targetAudience == null ? new ArrayList<>() : targetAudience;
    }
}
