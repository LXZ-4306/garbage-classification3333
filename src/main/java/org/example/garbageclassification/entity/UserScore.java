package org.example.garbageclassification.entity;

import jakarta.persistence.*;
import java.util.Date;

/**
 * 用户积分实体类
 * 用于管理用户的累计积分和游戏统计信息
 */
@Entity
@Table(name = "user_score")
public class UserScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "score_id")
    private Integer scoreId;

    @Column(name = "user_id", nullable = false, unique = true)
    private Integer userId;

    @Column(name = "player_name", nullable = false)
    private String playerName;

    @Column(name = "total_score", nullable = false)
    private Integer totalScore = 0; // 累计总积分

    @Column(name = "current_score", nullable = false)
    private Integer currentScore = 0; // 当前可用积分

    @Column(name = "total_games", nullable = false)
    private Integer totalGames = 0; // 总游戏次数

    @Column(name = "total_correct", nullable = false)
    private Integer totalCorrect = 0; // 总正确次数

    @Column(name = "total_questions", nullable = false)
    private Integer totalQuestions = 0; // 总答题数

    @Column(name = "highest_score", nullable = false)
    private Integer highestScore = 0; // 单局最高分

    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    // 构造方法
    public UserScore() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    public UserScore(Integer userId, String playerName) {
        this();
        this.userId = userId;
        this.playerName = playerName;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = new Date();
    }

    // Getter和Setter
    public Integer getScoreId() {
        return scoreId;
    }

    public void setScoreId(Integer scoreId) {
        this.scoreId = scoreId;
    }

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

    public Integer getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Integer totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getCurrentScore() {
        return currentScore;
    }

    public void setCurrentScore(Integer currentScore) {
        this.currentScore = currentScore;
    }

    public Integer getTotalGames() {
        return totalGames;
    }

    public void setTotalGames(Integer totalGames) {
        this.totalGames = totalGames;
    }

    public Integer getTotalCorrect() {
        return totalCorrect;
    }

    public void setTotalCorrect(Integer totalCorrect) {
        this.totalCorrect = totalCorrect;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Integer getHighestScore() {
        return highestScore;
    }

    public void setHighestScore(Integer highestScore) {
        this.highestScore = highestScore;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * 计算正确率
     */
    @Transient
    public Double getAccuracy() {
        if (totalQuestions == 0) {
            return 0.0;
        }
        return (double) totalCorrect / totalQuestions * 100;
    }

    @Override
    public String toString() {
        return "UserScore{" +
                "scoreId=" + scoreId +
                ", userId=" + userId +
                ", playerName='" + playerName + '\'' +
                ", totalScore=" + totalScore +
                ", currentScore=" + currentScore +
                ", totalGames=" + totalGames +
                ", totalCorrect=" + totalCorrect +
                ", totalQuestions=" + totalQuestions +
                ", highestScore=" + highestScore +
                '}';
    }
}

