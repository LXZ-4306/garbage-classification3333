package org.example.garbageclassification.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "game_record")
public class GameRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Integer recordId;

    @Column(name = "user_id", nullable = false)
    private Integer userId = 1; // 默认用户ID

    @Column(name = "player_name")
    private String playerName = "玩家"; // 玩家名称

    @Column(name = "game_mode")
    private Integer gameMode = 1;

    @Column(name = "score")
    private Integer score = 0;

    @Column(name = "correct_count")
    private Integer correctCount = 0;

    @Column(name = "total_count")
    private Integer totalCount = 0;

    @Column(name = "time_used")
    private Integer timeUsed = 0;

    @Column(name = "difficulty")
    private Integer difficulty = 1;

    @Column(name = "game_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date gameDate;

    // 构造方法
    public GameRecord() {
        this.gameDate = new Date();
    }

    // Getter和Setter
    public Integer getRecordId() { return recordId; }
    public void setRecordId(Integer recordId) { this.recordId = recordId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public Integer getGameMode() { return gameMode; }
    public void setGameMode(Integer gameMode) { this.gameMode = gameMode; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public Integer getCorrectCount() { return correctCount; }
    public void setCorrectCount(Integer correctCount) { this.correctCount = correctCount; }

    public Integer getTotalCount() { return totalCount; }
    public void setTotalCount(Integer totalCount) { this.totalCount = totalCount; }

    public Integer getTimeUsed() { return timeUsed; }
    public void setTimeUsed(Integer timeUsed) { this.timeUsed = timeUsed; }

    public Integer getDifficulty() { return difficulty; }
    public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }

    public Date getGameDate() { return gameDate; }
    public void setGameDate(Date gameDate) { this.gameDate = gameDate; }
}