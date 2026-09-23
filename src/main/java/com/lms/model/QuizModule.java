package com.lms.model;

public class QuizModule {
    private Long quizId;
    private Long moduleId;

    public QuizModule() {
    }

    public QuizModule(Long quizId, Long moduleId) {
        this.quizId = quizId;
        this.moduleId = moduleId;
    }

    public Long getQuizId() {
        return quizId;
    }

    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }
}

