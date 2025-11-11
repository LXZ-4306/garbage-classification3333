package org.example.garbageclassification.entity;

public class AnswerResponse {
    private boolean correct;
    private String correctAnswer;
    private String explanation;

    // 构造函数
    public AnswerResponse() {}

    public AnswerResponse(boolean correct, String correctAnswer, String explanation) {
        this.correct = correct;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
    }

    // Getter 和 Setter
    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}