package com.lms.model;

public class Question {
    private Long questionId;
    private Long moduleId;
    private String content;
    private String type;

    public Question() {
    }

    public Question(Long questionId, Long moduleId, String content, String type) {
        this.questionId = questionId;
        this.moduleId = moduleId;
        this.content = content;
        this.type = type;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}

