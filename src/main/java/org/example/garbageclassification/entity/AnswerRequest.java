package org.example.garbageclassification.entity;

public class AnswerRequest {
    private Long questionId;
    private String userAnswer;

    // 构造函数
    public AnswerRequest() {}

    public AnswerRequest(Long questionId, String userAnswer) {
        this.questionId = questionId;
        this.userAnswer = userAnswer;
    }

    // Getter 和 Setter
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getUserAnswer() { return userAnswer; }
    public void setUserAnswer(String userAnswer) { this.userAnswer = userAnswer; }
}