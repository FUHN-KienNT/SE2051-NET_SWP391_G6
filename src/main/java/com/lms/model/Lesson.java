package com.lms.model;

public class Lesson {

    private Long lessonId;
    private Long moduleId;
    private Long courseId;
    private String title;
    private Integer orderIndex;
    private String content;
    private String videoUrl;

    public Lesson() {
    }

    public Lesson(Long lessonId, Long moduleId, Long courseId, String title, Integer orderIndex) {
        this.lessonId = lessonId;
        this.moduleId = moduleId;
        this.courseId = courseId;
        this.title = title;
        this.orderIndex = orderIndex;
    }

    public Long getLessonId() {
        return lessonId;
    }

    public void setLessonId(Long lessonId) {
        this.lessonId = lessonId;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }
}
