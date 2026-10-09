package com.lms.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO chứa thông tin Module và danh sách Lesson bên trong dành cho Sidebar của Lesson View.
 */
public class StudentModuleDTO {
    private Long moduleId;
    private Long courseId;
    private Integer moduleNumber;
    private String title;
    private Integer orderIndex;
    private List<StudentLessonDTO> lessons = new ArrayList<>();
    private int completedCount;
    private int totalCount;
    private boolean expanded;

    public StudentModuleDTO() {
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

    public Integer getModuleNumber() {
        return moduleNumber;
    }

    public void setModuleNumber(Integer moduleNumber) {
        this.moduleNumber = moduleNumber;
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

    public List<StudentLessonDTO> getLessons() {
        return lessons;
    }

    public void setLessons(List<StudentLessonDTO> lessons) {
        this.lessons = lessons;
        recalculateStats();
    }

    public void addLesson(StudentLessonDTO lesson) {
        this.lessons.add(lesson);
        recalculateStats();
    }

    public void recalculateStats() {
        if (lessons != null) {
            this.totalCount = lessons.size();
            this.completedCount = (int) lessons.stream().filter(StudentLessonDTO::isCompleted).count();
        } else {
            this.totalCount = 0;
            this.completedCount = 0;
        }
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(int completedCount) {
        this.completedCount = completedCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }
}
