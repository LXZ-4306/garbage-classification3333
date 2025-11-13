package org.example.garbageclassification.service;

import org.example.garbageclassification.entity.GameRecord;
import org.example.garbageclassification.entity.UserScore;
import org.example.garbageclassification.repository.GameRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ScoreService {

    @Autowired
    private GameRecordRepository gameRecordRepository;

    @Autowired
    private UserScoreService userScoreService;

    /**
     * 计算单题得分
     * @param isCorrect 是否正确
     * @param difficulty 难度等级（1-5）
     * @param timeUsed 用时（秒）
     * @return 得分
     */
    public int calculateScore(boolean isCorrect, int difficulty, int timeUsed) {
        if (!isCorrect) {
            return 0;
        }

        int baseScore = 10; // 基础分
        int difficultyBonus = difficulty * 5; // 难度加成：难度1=5分，难度5=25分
        
        // 时间加成：30秒内完成有加成，越快加成越高
        int timeBonus = 0;
        if (timeUsed <= 5) {
            timeBonus = 20; // 5秒内完成，额外20分
        } else if (timeUsed <= 10) {
            timeBonus = 15; // 10秒内完成，额外15分
        } else if (timeUsed <= 20) {
            timeBonus = 10; // 20秒内完成，额外10分
        } else if (timeUsed <= 30) {
            timeBonus = 5; // 30秒内完成，额外5分
        }

        int totalScore = baseScore + difficultyBonus + timeBonus;
        System.out.println("📊 计算得分: 基础分=" + baseScore + ", 难度加成=" + difficultyBonus + 
                         ", 时间加成=" + timeBonus + ", 总分=" + totalScore);
        return totalScore;
    }

    /**
     * 保存游戏记录并更新用户积分
     */
    @Transactional
    public GameRecord saveGameRecord(String playerName, int score, int correctCount,
                                     int totalCount, int difficulty, int timeUsed, Integer userId) {
        // 保存游戏记录
        GameRecord record = new GameRecord();
        record.setPlayerName(playerName);
        record.setScore(score);
        record.setCorrectCount(correctCount);
        record.setTotalCount(totalCount);
        record.setDifficulty(difficulty);
        record.setTimeUsed(timeUsed);
        if (userId != null) {
            record.setUserId(userId);
        }
        GameRecord savedRecord = gameRecordRepository.save(record);

        // 更新用户积分
        if (userId != null) {
            userScoreService.addScore(userId, score, correctCount, totalCount, score);
            System.out.println("✅ 已更新用户 " + userId + " 的积分信息");
        }

        return savedRecord;
    }

    /**
     * 保存游戏记录（保留原有方法，向后兼容）
     */
    @Transactional
    public GameRecord saveGameRecord(String playerName, int score, int correctCount,
                                     int totalCount, int difficulty, int timeUsed) {
        return saveGameRecord(playerName, score, correctCount, totalCount, difficulty, timeUsed, 1);
    }

    /**
     * 获取游戏记录排行榜
     */
    public List<GameRecord> getLeaderboard(int limit) {
        return gameRecordRepository.findTopScores(limit);
    }

    /**
     * 保存消消乐游戏记录（专用方法）
     */
    @Transactional
    public GameRecord saveMatch3Record(GameRecord record) {
        // 确保游戏模式设置为2（消消乐）
        record.setGameMode(2);
        
        // 保存游戏记录
        GameRecord savedRecord = gameRecordRepository.save(record);
        
        // 更新用户积分
        if (record.getUserId() != null) {
            userScoreService.addScore(
                record.getUserId(), 
                record.getScore(), 
                0,  // 消消乐没有正确题数
                0,  // 消消乐没有总题数
                record.getScore()  // 消消乐的分数就是奖励分数
            );
            System.out.println("✅ 消消乐：已保存游戏记录并更新用户 " + record.getUserId() + " 的积分，分数: " + record.getScore());
        }
        
        return savedRecord;
    }

    /**
     * 获取消消乐排行榜（只显示游戏模式为2的记录）
     */
    public List<GameRecord> getMatch3Leaderboard(int limit) {
        return gameRecordRepository.findTopScoresByGameMode(2, limit);
    }

    /**
     * 获取答题游戏排行榜（只显示游戏模式为1的记录）
     */
    public List<GameRecord> getQuizLeaderboard(int limit) {
        return gameRecordRepository.findTopScoresByGameMode(1, limit);
    }

    /**
     * 获取玩家历史记录
     */
    public List<GameRecord> getPlayerHistory(String playerName) {
        return gameRecordRepository.findByPlayerNameOrderByGameDateDesc(playerName);
    }

    /**
     * 获取今日最佳成绩
     */
    public List<GameRecord> getTodayBestScores() {
        return gameRecordRepository.findTodayBestScores();
    }
}