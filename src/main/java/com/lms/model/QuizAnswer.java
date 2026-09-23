package com.lms.model;

public class QuizAnswer {
    private Long attemptId;
    private Long questionId;
    private Long optionId;
    private boolean correct;

    public QuizAnswer() {
    }

    public QuizAnswer(Long attemptId, Long questionId, Long optionId, boolean correct) {
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.optionId = optionId;
        this.correct = correct;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Long getOptionId() {
        return optionId;
    }

    public void setOptionId(Long optionId) {
        this.optionId = optionId;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
}

