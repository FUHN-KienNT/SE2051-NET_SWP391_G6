package com.lms.model;

public class AnswerOption {
    private Long optionId;
    private Long questionId;
    private String content;
    private boolean correct;

    public AnswerOption() {
    }

    public AnswerOption(Long optionId, Long questionId, String content, boolean correct) {
        this.optionId = optionId;
        this.questionId = questionId;
        this.content = content;
        this.correct = correct;
    }

    public Long getOptionId() {
        return optionId;
    }

    public void setOptionId(Long optionId) {
        this.optionId = optionId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
}

