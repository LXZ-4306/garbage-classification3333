package org.example.garbageclassification.service;

import org.example.garbageclassification.entity.User;
import org.example.garbageclassification.entity.UserScore;
import org.example.garbageclassification.repository.UserRepository;
import org.example.garbageclassification.repository.UserScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * 用户积分服务
 * 负责管理用户的积分、统计信息等
 */
@Service
public class UserScoreService {

    @Autowired
    private UserScoreRepository userScoreRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 从User表获取真实用户名（优先nickname，其次username）
     */
    private String getRealUserName(Integer userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // 优先使用nickname，如果为空则使用username
            return user.getNickname() != null && !user.getNickname().isEmpty() 
                ? user.getNickname() 
                : user.getUsername();
        }
        // 如果用户不存在，返回占位符
        return "玩家" + userId;
    }

    /**
     * 获取或创建用户积分记录
     */
    @Transactional
    public UserScore getOrCreateUserScore(Integer userId, String playerName) {
        // 如果playerName是占位符，尝试从User表获取真实用户名
        if (playerName == null || playerName.isEmpty() || playerName.equals("玩家" + userId)) {
            playerName = getRealUserName(userId);
        }

        Optional<UserScore> existing = userScoreRepository.findByUserId(userId);
        if (existing.isPresent()) {
            // 更新玩家名称为真实用户名（如果当前是占位符或已变化）
            UserScore userScore = existing.get();
            String realUserName = getRealUserName(userId);
            // 如果当前是占位符或与真实用户名不同，则更新
            if (userScore.getPlayerName().equals("玩家" + userId) || 
                (!userScore.getPlayerName().equals(realUserName) && !realUserName.equals("玩家" + userId))) {
                userScore.setPlayerName(realUserName);
                userScoreRepository.save(userScore);
            }
            return userScore;
        }

        // 创建新用户积分记录，使用真实用户名
        UserScore newUserScore = new UserScore(userId, playerName);
        return userScoreRepository.save(newUserScore);
    }

    /**
     * 增加积分
     */
    @Transactional
    public UserScore addScore(Integer userId, int score, int correctCount, int totalCount, int gameScore) {
        // 获取或创建用户积分记录，会自动从User表获取真实用户名
        UserScore userScore = getOrCreateUserScore(userId, null);

        // 更新积分
        userScore.setTotalScore(userScore.getTotalScore() + score);
        userScore.setCurrentScore(userScore.getCurrentScore() + score);

        // 更新统计信息
        userScore.setTotalGames(userScore.getTotalGames() + 1);
        userScore.setTotalCorrect(userScore.getTotalCorrect() + correctCount);
        userScore.setTotalQuestions(userScore.getTotalQuestions() + totalCount);

        // 更新单局最高分
        if (gameScore > userScore.getHighestScore()) {
            userScore.setHighestScore(gameScore);
        }

        // 确保玩家名称是最新的真实用户名
        String realUserName = getRealUserName(userId);
        if (!userScore.getPlayerName().equals(realUserName) && !realUserName.equals("玩家" + userId)) {
            userScore.setPlayerName(realUserName);
        }

        return userScoreRepository.save(userScore);
    }

    /**
     * 获取用户积分信息
     */
    public UserScore getUserScore(Integer userId) {
        // 会自动从User表获取真实用户名
        return getOrCreateUserScore(userId, null);
    }

    /**
     * 更新排行榜记录中的玩家名称为真实用户名（仅更新内存中的对象）
     */
    private void updateLeaderboardPlayerNames(List<UserScore> leaderboard) {
        for (UserScore userScore : leaderboard) {
            // 如果当前是占位符，从User表获取真实用户名并更新
            if (userScore.getPlayerName() == null || 
                userScore.getPlayerName().isEmpty() || 
                userScore.getPlayerName().equals("玩家" + userScore.getUserId())) {
                String realUserName = getRealUserName(userScore.getUserId());
                if (!realUserName.equals("玩家" + userScore.getUserId())) {
                    userScore.setPlayerName(realUserName);
                    // 异步更新数据库（不阻塞返回）
                    updatePlayerNameInDb(userScore.getUserId(), realUserName);
                }
            }
        }
    }

    /**
     * 在数据库中更新玩家名称
     */
    @Transactional
    public void updatePlayerNameInDb(Integer userId, String playerName) {
        Optional<UserScore> userScoreOpt = userScoreRepository.findByUserId(userId);
        if (userScoreOpt.isPresent()) {
            UserScore userScore = userScoreOpt.get();
            if (!userScore.getPlayerName().equals(playerName)) {
                userScore.setPlayerName(playerName);
                userScoreRepository.save(userScore);
            }
        }
    }

    /**
     * 获取积分排行榜
     */
    public List<UserScore> getScoreLeaderboard(int limit) {
        List<UserScore> leaderboard = userScoreRepository.findTopScoresByTotalScore(limit);
        // 确保所有记录的玩家名称都是真实用户名（仅更新内存中的对象）
        updateLeaderboardPlayerNames(leaderboard);
        return leaderboard;
    }

    /**
     * 获取单局最高分排行榜
     */
    public List<UserScore> getHighestScoreLeaderboard(int limit) {
        List<UserScore> leaderboard = userScoreRepository.findTopScoresByHighestScore(limit);
        // 确保所有记录的玩家名称都是真实用户名（仅更新内存中的对象）
        updateLeaderboardPlayerNames(leaderboard);
        return leaderboard;
    }

    /**
     * 消费积分（如果后续需要积分兑换等功能）
     */
    @Transactional
    public boolean consumeScore(Integer userId, int score) {
        Optional<UserScore> userScoreOpt = userScoreRepository.findByUserId(userId);
        if (userScoreOpt.isEmpty()) {
            return false;
        }

        UserScore userScore = userScoreOpt.get();
        if (userScore.getCurrentScore() < score) {
            return false; // 积分不足
        }

        userScore.setCurrentScore(userScore.getCurrentScore() - score);
        userScoreRepository.save(userScore);
        return true;
    }

    /**
     * 重置用户积分（管理员功能，可选）
     */
    @Transactional
    public UserScore resetUserScore(Integer userId) {
        // 会自动从User表获取真实用户名
        UserScore userScore = getOrCreateUserScore(userId, null);
        userScore.setTotalScore(0);
        userScore.setCurrentScore(0);
        userScore.setTotalGames(0);
        userScore.setTotalCorrect(0);
        userScore.setTotalQuestions(0);
        userScore.setHighestScore(0);
        return userScoreRepository.save(userScore);
    }
}

