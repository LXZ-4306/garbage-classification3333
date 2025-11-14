package org.example.garbageclassification.entity;

import java.util.Date;

/**
 * 排行榜条目（用于累计总分排名）
 */
public class LeaderboardEntry {
    private Integer userId;
    private String playerName;
    private Long totalScore;
    private Long gameCount;
    private Integer highestScore;
    private Long totalCorrect;
    private Long totalQuestions;
    private Double accuracy;
    private Date lastGameDate;

    public LeaderboardEntry() {
    }

    public LeaderboardEntry(Integer userId, String playerName, Long totalScore, Long gameCount, 
                           Integer highestScore, Long totalCorrect, Long totalQuestions, Date lastGameDate) {
        this.userId = userId;
        this.playerName = playerName;
        this.totalScore = totalScore;
        this.gameCount = gameCount;
        this.highestScore = highestScore;
        this.totalCorrect = totalCorrect;
        this.totalQuestions = totalQuestions;
        this.lastGameDate = lastGameDate;
        // 计算正确率
        this.accuracy = totalQuestions > 0 ? (totalCorrect * 100.0 / totalQuestions) : 0.0;
    }

    // Getters and Setters
    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public Long getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Long totalScore) {
        this.totalScore = totalScore;
    }

    public Long getGameCount() {
        return gameCount;
    }

    public void setGameCount(Long gameCount) {
        this.gameCount = gameCount;
    }

    public Integer getHighestScore() {
        return highestScore;
    }

    public void setHighestScore(Integer highestScore) {
        this.highestScore = highestScore;
    }

    public Date getLastGameDate() {
        return lastGameDate;
    }

    public void setLastGameDate(Date lastGameDate) {
        this.lastGameDate = lastGameDate;
    }

    public Long getTotalCorrect() {
        return totalCorrect;
    }

    public void setTotalCorrect(Long totalCorrect) {
        this.totalCorrect = totalCorrect;
    }

    public Long getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Long totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Double getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(Double accuracy) {
        this.accuracy = accuracy;
    }

    @Override
    public String toString() {
        return "LeaderboardEntry{" +
                "userId=" + userId +
                ", playerName='" + playerName + '\'' +
                ", totalScore=" + totalScore +
                ", gameCount=" + gameCount +
                ", highestScore=" + highestScore +
                ", totalCorrect=" + totalCorrect +
                ", totalQuestions=" + totalQuestions +
                ", accuracy=" + accuracy +
                ", lastGameDate=" + lastGameDate +
                '}';
    }
}
