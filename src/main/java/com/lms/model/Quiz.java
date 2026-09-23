package com.lms.model;

public class Quiz {
    private Long quizId;
    private Long courseId;
    private String title;
    private Integer passScore;

    public Quiz() {
    }

    public Quiz(Long quizId, Long courseId, String title, Integer passScore) {
        this.quizId = quizId;
        this.courseId = courseId;
        this.title = title;
        this.passScore = passScore;
    }

    public Long getQuizId() {
        return quizId;
    }

    public void setQuizId(Long quizId) {
        this.quizId = quizId;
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

    public Integer getPassScore() {
        return passScore;
    }

    public void setPassScore(Integer passScore) {
        this.passScore = passScore;
    }
}

