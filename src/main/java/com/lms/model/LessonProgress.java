package com.lms.model;

import java.time.LocalDateTime;

public class LessonProgress {
    private Long progressId;
    private Long userId;
    private Long lessonId;
    private LocalDateTime completedAt;

    public LessonProgress() {
    }

    public LessonProgress(Long progressId, Long userId, Long lessonId, LocalDateTime completedAt) {
        this.progressId = progressId;
        this.userId = userId;
        this.lessonId = lessonId;
        this.completedAt = completedAt;
    }

    public Long getProgressId() {
        return progressId;
    }

    public void setProgressId(Long progressId) {
        this.progressId = progressId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getLessonId() {
        return lessonId;
    }

    public void setLessonId(Long lessonId) {
        this.lessonId = lessonId;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}

