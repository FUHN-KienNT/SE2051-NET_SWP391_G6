package com.lms.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO tổng hợp toàn bộ dữ liệu cần thiết cho màn hình Lesson View của Student.
 */
public class LessonViewDTO {
    private Long courseId;
    private String courseTitle;
    private String categoryName;
    private String categoryTag;
    private int totalLessons;
    private int completedLessons;
    private int remainingLessons;
    private int progressPercent;

    private List<StudentModuleDTO> modules = new ArrayList<>();
    private StudentLessonDTO currentLesson;
    private StudentLessonDTO prevLesson;
    private StudentLessonDTO nextLesson;

    public LessonViewDTO() {
    }

    public void recalculateProgress() {
        int total = 0;
        int completed = 0;
        if (modules != null) {
            for (StudentModuleDTO m : modules) {
                m.recalculateStats();
                total += m.getTotalCount();
                completed += m.getCompletedCount();
            }
        }
        this.totalLessons = total;
        this.completedLessons = completed;
        this.remainingLessons = Math.max(0, total - completed);
        this.progressPercent = (total > 0) ? Math.round((float) completed / total * 100) : 0;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryTag() {
        return categoryTag;
    }

    public void setCategoryTag(String categoryTag) {
        this.categoryTag = categoryTag;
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

    public int getRemainingLessons() {
        return remainingLessons;
    }

    public void setRemainingLessons(int remainingLessons) {
        this.remainingLessons = remainingLessons;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(int progressPercent) {
        this.progressPercent = progressPercent;
    }

    public List<StudentModuleDTO> getModules() {
        return modules;
    }

    public void setModules(List<StudentModuleDTO> modules) {
        this.modules = modules;
        recalculateProgress();
    }

    public StudentLessonDTO getCurrentLesson() {
        return currentLesson;
    }

    public void setCurrentLesson(StudentLessonDTO currentLesson) {
        this.currentLesson = currentLesson;
    }

    public StudentLessonDTO getPrevLesson() {
        return prevLesson;
    }

    public void setPrevLesson(StudentLessonDTO prevLesson) {
        this.prevLesson = prevLesson;
    }

    public StudentLessonDTO getNextLesson() {
        return nextLesson;
    }

    public void setNextLesson(StudentLessonDTO nextLesson) {
        this.nextLesson = nextLesson;
    }
}
