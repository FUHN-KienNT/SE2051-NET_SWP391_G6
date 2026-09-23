package com.lms.model;

public class Course {
    private Long courseId;
    private Long categoryId;
    private String title;
    private String status;
    private Long createdBy;

    public Course() {
    }

    public Course(Long courseId, Long categoryId, String title, String status, Long createdBy) {
        this.courseId = courseId;
        this.categoryId = categoryId;
        this.title = title;
        this.status = status;
        this.createdBy = createdBy;
    }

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
}

