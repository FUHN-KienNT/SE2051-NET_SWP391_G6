package com.lms.model;

/** Entity mapping for the ERD table named module. */
public class CourseModule {
    private Long moduleId;
    private Long courseId;
    private String title;
    private Integer orderIndex;
    private Integer nextLessonOrder;

    public CourseModule() {
    }

    public CourseModule(Long moduleId, Long courseId, String title, Integer orderIndex) {
        this.moduleId = moduleId;
        this.courseId = courseId;
        this.title = title;
        this.orderIndex = orderIndex;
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

    public Integer getNextLessonOrder() {
        return nextLessonOrder;
    }

    public void setNextLessonOrder(Integer nextLessonOrder) {
        this.nextLessonOrder = nextLessonOrder;
    }
}
