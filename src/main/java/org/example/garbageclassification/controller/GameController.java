package org.example.garbageclassification.controller;

import org.example.garbageclassification.entity.Category;
import org.example.garbageclassification.entity.GarbageItem;
import org.example.garbageclassification.entity.GameRecord;
import org.example.garbageclassification.entity.LeaderboardEntry;
import org.example.garbageclassification.entity.UserScore;
import org.example.garbageclassification.service.GameService;
import org.example.garbageclassification.service.ScoreService;
import org.example.garbageclassification.service.UserScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // 允许所有跨域请求，便于Android应用访问
public class GameController {

    @Autowired
    private GameService gameService;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private UserScoreService userScoreService;

    // 健康检查接口
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "垃圾分类游戏后端服务运行正常");
        response.put("version", "1.0.0");
        return ResponseEntity.ok(response);
    }

    // 获取所有分类
    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getCategories() {
        List<Category> categories = gameService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    // 获取随机题目（支持可选难度参数）
    @GetMapping("/questions/random")
    public ResponseEntity<List<GarbageItem>> getRandomQuestions(
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(defaultValue = "10") int count) {

        // 如果未指定难度，传入null，会从所有难度中随机选择
        List<GarbageItem> questions = gameService.getRandomQuestions(difficulty, count);
        return ResponseEntity.ok(questions);
    }

    // 提交答案并计分（单题）
    @PostMapping("/game/answer")
    public ResponseEntity<Map<String, Object>> submitAnswer(@RequestBody Map<String, Object> answerData) {
        try {
            Integer questionId = (Integer) answerData.get("questionId");
            String userAnswer = (String) answerData.get("userAnswer");
            String correctAnswer = (String) answerData.get("correctAnswer");
            Integer difficulty = answerData.get("difficulty") != null ? 
                ((Number) answerData.get("difficulty")).intValue() : 1;
            Integer timeUsed = answerData.get("timeUsed") != null ? 
                ((Number) answerData.get("timeUsed")).intValue() : 0;
            String playerName = (String) answerData.get("playerName");
            Integer userId = answerData.get("userId") != null ? 
                ((Number) answerData.get("userId")).intValue() : 1;

            boolean isCorrect = userAnswer != null && userAnswer.equals(correctAnswer);
            int score = scoreService.calculateScore(isCorrect, difficulty, timeUsed);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("correct", isCorrect);
            response.put("score", score);
            response.put("correctAnswer", correctAnswer);
            response.put("message", isCorrect ? "回答正确！获得 " + score + " 分！" : "回答错误！");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "提交答案失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 批量提交答案并计分（多题统一提交）
    @PostMapping("/game/submit-batch")
    public ResponseEntity<Map<String, Object>> submitBatchAnswers(@RequestBody Map<String, Object> batchData) {
        try {
            Integer userId = batchData.get("userId") != null ? 
                ((Number) batchData.get("userId")).intValue() : 1;
            String playerName = (String) batchData.get("playerName");
            if (playerName == null || playerName.isEmpty()) {
                playerName = "玩家" + userId;
            }
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> answers = (List<Map<String, Object>>) batchData.get("answers");
            Integer totalTimeUsed = batchData.get("totalTimeUsed") != null ? 
                ((Number) batchData.get("totalTimeUsed")).intValue() : 0;
            
            if (answers == null || answers.isEmpty()) {
                throw new IllegalArgumentException("答案列表不能为空");
            }
            
            List<Map<String, Object>> questionResults = new ArrayList<>();
            int totalScore = 0;
            int correctCount = 0;
            int totalCount = answers.size();
            
            // 处理每道题
            for (Map<String, Object> answerData : answers) {
                Integer questionId = answerData.get("questionId") != null ? 
                    ((Number) answerData.get("questionId")).intValue() : null;
                String userAnswer = (String) answerData.get("userAnswer");
                String correctAnswer = (String) answerData.get("correctAnswer");
                Integer difficulty = answerData.get("difficulty") != null ? 
                    ((Number) answerData.get("difficulty")).intValue() : 1;
                Integer timeUsed = answerData.get("timeUsed") != null ? 
                    ((Number) answerData.get("timeUsed")).intValue() : 0;
                
                boolean isCorrect = userAnswer != null && userAnswer.equals(correctAnswer);
                int score = scoreService.calculateScore(isCorrect, difficulty, timeUsed);
                
                if (isCorrect) {
                    correctCount++;
                }
                totalScore += score;
                
                Map<String, Object> questionResult = new HashMap<>();
                questionResult.put("questionId", questionId);
                questionResult.put("correct", isCorrect);
                questionResult.put("score", score);
                questionResult.put("userAnswer", userAnswer);
                questionResult.put("correctAnswer", correctAnswer);
                questionResults.add(questionResult);
            }
            
            // 计算平均难度
            int avgDifficulty = answers.stream()
                .mapToInt(a -> a.get("difficulty") != null ? 
                    ((Number) a.get("difficulty")).intValue() : 1)
                .sum() / answers.size();
            
            // 保存游戏记录并更新积分
            GameRecord savedRecord = scoreService.saveGameRecord(
                playerName, totalScore, correctCount, totalCount, 
                avgDifficulty, totalTimeUsed, userId);
            
            // 获取更新后的用户积分信息
            UserScore userScore = userScoreService.getUserScore(userId);
            
            double accuracy = totalCount > 0 ? (double) correctCount / totalCount * 100 : 0;
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "答题完成！");
            response.put("totalScore", totalScore);
            response.put("correctCount", correctCount);
            response.put("totalCount", totalCount);
            response.put("accuracy", String.format("%.1f", accuracy));
            response.put("questionResults", questionResults);
            response.put("recordId", savedRecord.getRecordId());
            response.put("userScore", Map.of(
                "totalScore", userScore.getTotalScore(),
                "currentScore", userScore.getCurrentScore(),
                "totalGames", userScore.getTotalGames(),
                "highestScore", userScore.getHighestScore(),
                "accuracy", String.format("%.2f", userScore.getAccuracy()) + "%"
            ));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "提交答案失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 保存游戏记录（增强版，自动更新积分）
    @PostMapping("/game/record")
    public ResponseEntity<Map<String, Object>> saveGameRecord(@RequestBody Map<String, Object> recordData) {
        try {
            String playerName = (String) recordData.get("playerName");
            Integer score = recordData.get("score") != null ? 
                ((Number) recordData.get("score")).intValue() : 0;
            Integer correctCount = recordData.get("correctCount") != null ? 
                ((Number) recordData.get("correctCount")).intValue() : 0;
            Integer totalCount = recordData.get("totalCount") != null ? 
                ((Number) recordData.get("totalCount")).intValue() : 0;
            Integer difficulty = recordData.get("difficulty") != null ? 
                ((Number) recordData.get("difficulty")).intValue() : 1;
            Integer timeUsed = recordData.get("timeUsed") != null ? 
                ((Number) recordData.get("timeUsed")).intValue() : 0;
            Integer userId = recordData.get("userId") != null ? 
                ((Number) recordData.get("userId")).intValue() : 1;

            if (playerName == null || playerName.isEmpty()) {
                playerName = "玩家" + userId;
            }

            // 保存游戏记录并更新积分
            GameRecord savedRecord = scoreService.saveGameRecord(
                playerName, score, correctCount, totalCount, difficulty, timeUsed, userId);

            // 获取更新后的用户积分信息
            UserScore userScore = userScoreService.getUserScore(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "游戏记录保存成功，积分已更新");
            response.put("recordId", savedRecord.getRecordId());
            response.put("userScore", Map.of(
                "totalScore", userScore.getTotalScore(),
                "currentScore", userScore.getCurrentScore(),
                "totalGames", userScore.getTotalGames(),
                "highestScore", userScore.getHighestScore(),
                "accuracy", String.format("%.2f", userScore.getAccuracy()) + "%"
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "保存失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 获取用户游戏记录
    @GetMapping("/game/records/{userId}")
    public ResponseEntity<List<GameRecord>> getUserRecords(@PathVariable Integer userId) {
        List<GameRecord> records = gameService.getUserRecords(userId);
        return ResponseEntity.ok(records);
    }

    // 获取游戏记录排行榜
    @GetMapping("/game/leaderboard")
    public ResponseEntity<List<GameRecord>> getLeaderboard(@RequestParam(defaultValue = "10") int limit) {
        List<GameRecord> leaderboard = scoreService.getLeaderboard(limit);
        return ResponseEntity.ok(leaderboard);
    }

    // ============= 用户积分相关API =============

    /**
     * 获取用户积分信息
     */
    /**
     * 获取用户积分信息
     * @deprecated 此接口返回user_score表的混合数据，已废弃。请使用 /user/quiz/stats/{userId} 或 /user/match3/stats/{userId}
     */
    @Deprecated
    @GetMapping("/user/score/{userId}")
    public ResponseEntity<Map<String, Object>> getUserScore(@PathVariable Integer userId) {
        try {
            UserScore userScore = userScoreService.getUserScore(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("userId", userScore.getUserId());
            response.put("playerName", userScore.getPlayerName());
            response.put("totalScore", userScore.getTotalScore());
            response.put("currentScore", userScore.getCurrentScore());
            response.put("totalGames", userScore.getTotalGames());
            response.put("totalCorrect", userScore.getTotalCorrect());
            response.put("totalQuestions", userScore.getTotalQuestions());
            response.put("highestScore", userScore.getHighestScore());
            response.put("accuracy", String.format("%.2f", userScore.getAccuracy()) + "%");
            response.put("updatedAt", userScore.getUpdatedAt());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取用户积分失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取用户答题游戏统计（只统计game_mode=1）
     */
    @GetMapping("/user/quiz/stats/{userId}")
    public ResponseEntity<Map<String, Object>> getQuizStats(@PathVariable Integer userId) {
        try {
            Map<String, Object> stats = scoreService.getQuizStats(userId);
            stats.put("success", true);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取答题统计失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取用户消消乐游戏统计（只统计game_mode=2）
     */
    @GetMapping("/user/match3/stats/{userId}")
    public ResponseEntity<Map<String, Object>> getMatch3Stats(@PathVariable Integer userId) {
        try {
            Map<String, Object> stats = scoreService.getMatch3Stats(userId);
            stats.put("success", true);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取消消乐统计失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取积分排行榜（按累计总积分）
     * @deprecated 此接口使用user_score表的混合数据，已废弃。请使用 /game/quiz/leaderboard 或 /game/match3/leaderboard
     */
    @Deprecated
    @GetMapping("/user/score/leaderboard/total")
    public ResponseEntity<List<UserScore>> getTotalScoreLeaderboard(
            @RequestParam(defaultValue = "10") int limit) {
        List<UserScore> leaderboard = userScoreService.getScoreLeaderboard(limit);
        return ResponseEntity.ok(leaderboard);
    }

    /**
     * 获取积分排行榜（按单局最高分）
     * @deprecated 此接口使用user_score表的混合数据，已废弃。请使用 /game/quiz/leaderboard 或 /game/match3/leaderboard
     */
    @Deprecated
    @GetMapping("/user/score/leaderboard/highest")
    public ResponseEntity<List<UserScore>> getHighestScoreLeaderboard(
            @RequestParam(defaultValue = "10") int limit) {
        List<UserScore> leaderboard = userScoreService.getHighestScoreLeaderboard(limit);
        return ResponseEntity.ok(leaderboard);
    }

    /**
     * 获取答题游戏排行榜（按用户累计总分排名）
     */
    @GetMapping("/game/quiz/leaderboard")
    public ResponseEntity<List<LeaderboardEntry>> getQuizLeaderboard(
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(defaultValue = "total") String type) {
        List<LeaderboardEntry> leaderboard;
        if ("accuracy".equals(type)) {
            leaderboard = scoreService.getQuizLeaderboardByAccuracy(limit);
        } else {
            leaderboard = scoreService.getQuizLeaderboardByTotalScore(limit);
        }
        return ResponseEntity.ok(leaderboard);
    }

    /**
     * 获取消消乐排行榜（按用户累计总分排名）
     */
    @GetMapping("/game/match3/leaderboard")
    public ResponseEntity<List<LeaderboardEntry>> getMatch3Leaderboard(
            @RequestParam(defaultValue = "100") int limit) {
        List<LeaderboardEntry> leaderboard = scoreService.getMatch3LeaderboardByTotalScore(limit);
        return ResponseEntity.ok(leaderboard);
    }

    /**
     * 获取今日最佳成绩
     */
    @GetMapping("/game/today-best")
    public ResponseEntity<List<GameRecord>> getTodayBestScores() {
        List<GameRecord> todayBest = scoreService.getTodayBestScores();
        return ResponseEntity.ok(todayBest);
    }

    /**
     * 提交消消乐游戏分数
     */
    @PostMapping("/game/match3/submit")
    public ResponseEntity<Map<String, Object>> submitMatch3Score(
            @RequestBody Map<String, Object> gameData) {
        try {
            String username = (String) gameData.get("username");
            Integer score = gameData.get("score") != null ? 
                ((Number) gameData.get("score")).intValue() : 0;
            Integer userId = gameData.get("userId") != null ? 
                ((Number) gameData.get("userId")).intValue() : 1;
            
            if (username == null || username.isEmpty()) {
                throw new IllegalArgumentException("用户名不能为空");
            }

            // 创建游戏记录
            GameRecord record = new GameRecord();
            record.setPlayerName(username);
            record.setScore(score);
            record.setCorrectCount(0);      // 消消乐没有正确率
            record.setTotalCount(0);        // 消消乐没有题目数
            record.setDifficulty(1);        // 难度默认为1
            record.setTimeUsed(0);          // 消消乐没有计时
            record.setUserId(userId);
            record.setGameMode(2);          // 重要：设置游戏模式为2（消消乐）
            
            // 保存游戏记录
            GameRecord saved = scoreService.saveMatch3Record(record);
            
            // 获取更新后的用户积分
            UserScore userScore = userScoreService.getUserScore(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "消消乐分数提交成功");
            response.put("gameRecord", saved);
            response.put("userScore", userScore);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "提交失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 创建或更新用户积分（用于首次登录或注册）
     */
    @PostMapping("/user/score")
    public ResponseEntity<Map<String, Object>> createOrUpdateUserScore(
            @RequestBody Map<String, Object> userData) {
        try {
            Integer userId = userData.get("userId") != null ? 
                ((Number) userData.get("userId")).intValue() : null;
            String playerName = (String) userData.get("playerName");
            
            if (userId == null) {
                throw new IllegalArgumentException("userId不能为空");
            }
            if (playerName == null || playerName.isEmpty()) {
                playerName = "玩家" + userId;
            }

            UserScore userScore = userScoreService.getOrCreateUserScore(userId, playerName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "用户积分信息已创建或更新");
            response.put("userScore", userScore);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "操作失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}