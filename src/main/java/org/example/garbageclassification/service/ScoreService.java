package org.example.garbageclassification.service;

import org.example.garbageclassification.entity.GameRecord;
import org.example.garbageclassification.entity.LeaderboardEntry;
import org.example.garbageclassification.entity.UserScore;
import org.example.garbageclassification.repository.GameRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.ArrayList;
import java.util.Date;
import java.math.BigInteger;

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
        record.setGameMode(1); // 设置为答题游戏模式
        if (userId != null) {
            record.setUserId(userId);
        }
        GameRecord savedRecord = gameRecordRepository.save(record);

        // ✅ 不再更新user_score表，只保存到game_record表
        if (userId != null) {
            System.out.println("✅ 答题游戏：已保存游戏记录，用户 " + userId + "，分数: " + score);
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
        
        // ✅ 不再更新user_score表，只保存到game_record表
        if (record.getUserId() != null) {
            System.out.println("✅ 消消乐：已保存游戏记录，用户 " + record.getUserId() + "，分数: " + record.getScore());
        }
        
        return savedRecord;
    }

    /**
     * 获取消消乐排行榜（只显示游戏模式为2的记录）
     * @deprecated 此方法返回单次游戏分数排名，已废弃。请使用 getMatch3LeaderboardByTotalScore
     */
    @Deprecated
    public List<GameRecord> getMatch3Leaderboard(int limit) {
        return gameRecordRepository.findTopScoresByGameMode(2, limit);
    }

    /**
     * 获取答题游戏排行榜（只显示游戏模式为1的记录）
     * @deprecated 此方法返回单次游戏分数排名，已废弃。请使用 getQuizLeaderboardByTotalScore
     */
    @Deprecated
    public List<GameRecord> getQuizLeaderboard(int limit) {
        return gameRecordRepository.findTopScoresByGameMode(1, limit);
    }

    /**
     * 获取答题游戏排行榜（按用户累计总分排名）
     */
    public List<LeaderboardEntry> getQuizLeaderboardByTotalScore(int limit) {
        List<Object[]> results = gameRecordRepository.findQuizLeaderboardByTotalScore(limit);
        return buildLeaderboardEntries(results);
    }

    /**
     * 获取答题游戏排行榜（按正确率排名）
     */
    public List<LeaderboardEntry> getQuizLeaderboardByAccuracy(int limit) {
        List<Object[]> results = gameRecordRepository.findQuizLeaderboardByAccuracy(limit);
        return buildLeaderboardEntries(results);
    }

    /**
     * 构建排行榜条目列表
     */
    private List<LeaderboardEntry> buildLeaderboardEntries(List<Object[]> results) {
        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        
        for (Object[] row : results) {
            Integer userId = (Integer) row[0];
            String playerName = (String) row[1];
            Long totalScore = ((Number) row[2]).longValue();
            Long gameCount = ((Number) row[3]).longValue();
            Integer highestScore = (Integer) row[4];
            Long totalCorrect = row[5] != null ? ((Number) row[5]).longValue() : 0L;
            Long totalQuestions = row[6] != null ? ((Number) row[6]).longValue() : 0L;
            Date lastGameDate = row[7] != null ? (Date) row[7] : null;
            
            LeaderboardEntry entry = new LeaderboardEntry(userId, playerName, totalScore, gameCount, 
                                                         highestScore, totalCorrect, totalQuestions, lastGameDate);
            leaderboard.add(entry);
        }
        
        return leaderboard;
    }

    /**
     * 获取消消乐排行榜（按用户累计总分排名）
     */
    public List<LeaderboardEntry> getMatch3LeaderboardByTotalScore(int limit) {
        List<Object[]> results = gameRecordRepository.findMatch3LeaderboardByTotalScore(limit);
        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        
        for (Object[] row : results) {
            Integer userId = (Integer) row[0];
            String playerName = (String) row[1];
            Long totalScore = ((Number) row[2]).longValue();
            Long gameCount = ((Number) row[3]).longValue();
            Integer highestScore = (Integer) row[4];
            Date lastGameDate = (Date) row[5];
            
            // 消消乐没有正确率，传0
            LeaderboardEntry entry = new LeaderboardEntry(userId, playerName, totalScore, gameCount, 
                                                         highestScore, 0L, 0L, lastGameDate);
            leaderboard.add(entry);
        }
        
        return leaderboard;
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

    /**
     * 获取用户答题游戏统计（只统计game_mode=1的记录）
     */
    public java.util.Map<String, Object> getQuizStats(Integer userId) {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        // 获取所有答题游戏记录
        List<GameRecord> quizRecords = gameRecordRepository.findByUserIdAndGameMode(userId, 1);
        
        // 统计数据
        int totalGames = quizRecords.size();
        int totalScore = 0;
        int totalCorrect = 0;
        int totalQuestions = 0;
        Integer highestScore = gameRecordRepository.findMaxScoreByUserIdAndGameMode(userId, 1);
        
        for (GameRecord record : quizRecords) {
            totalScore += (record.getScore() != null ? record.getScore() : 0);
            totalCorrect += (record.getCorrectCount() != null ? record.getCorrectCount() : 0);
            totalQuestions += (record.getTotalCount() != null ? record.getTotalCount() : 0);
        }
        
        // 计算正确率
        double accuracy = totalQuestions > 0 ? (totalCorrect * 100.0 / totalQuestions) : 0.0;
        
        stats.put("totalScore", totalScore);
        stats.put("totalGames", totalGames);
        stats.put("totalCorrect", totalCorrect);
        stats.put("totalQuestions", totalQuestions);
        stats.put("highestScore", highestScore != null ? highestScore : 0);
        stats.put("accuracy", String.format("%.2f%%", accuracy));
        stats.put("currentScore", totalScore); // 答题游戏中，当前积分等于累计积分
        
        return stats;
    }

    /**
     * 获取用户消消乐游戏统计（只统计game_mode=2的记录）
     */
    public java.util.Map<String, Object> getMatch3Stats(Integer userId) {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        // 获取所有消消乐游戏记录
        List<GameRecord> match3Records = gameRecordRepository.findByUserIdAndGameMode(userId, 2);
        
        // 统计数据
        int totalGames = match3Records.size();
        int totalScore = 0;
        Integer highestScore = gameRecordRepository.findMaxScoreByUserIdAndGameMode(userId, 2);
        
        for (GameRecord record : match3Records) {
            totalScore += (record.getScore() != null ? record.getScore() : 0);
        }
        
        stats.put("totalScore", totalScore);
        stats.put("totalGames", totalGames);
        stats.put("highestScore", highestScore != null ? highestScore : 0);
        stats.put("currentScore", totalScore); // 消消乐中，当前积分等于累计积分
        
        return stats;
    }
}