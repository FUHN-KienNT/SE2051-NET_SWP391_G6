package com.lms.model;

import java.time.LocalDateTime;

public class Registration {
    private Long registrationId;
    private Long userId;
    private Long courseId;
    private String status;
    private LocalDateTime enrolledAt;

    public Registration() {
    }

    public Registration(Long registrationId, Long userId, Long courseId, String status,
                        LocalDateTime enrolledAt) {
        this.registrationId = registrationId;
        this.userId = userId;
        this.courseId = courseId;
        this.status = status;
        this.enrolledAt = enrolledAt;
    }

    public Long getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(Long registrationId) {
        this.registrationId = registrationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }

    public void setEnrolledAt(LocalDateTime enrolledAt) {
        this.enrolledAt = enrolledAt;
    }
}

