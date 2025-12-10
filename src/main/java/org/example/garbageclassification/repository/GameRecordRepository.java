package org.example.garbageclassification.repository;

import org.example.garbageclassification.entity.GameRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GameRecordRepository extends JpaRepository<GameRecord, Integer> {

    // 根据用户ID查询记录
    List<GameRecord> findByUserIdOrderByGameDateDesc(Integer userId);

    // 根据玩家名称查询记录
    List<GameRecord> findByPlayerNameOrderByGameDateDesc(String playerName);

    // 获取排行榜（前N名）
    @Query(value = "SELECT * FROM game_record ORDER BY score DESC, game_date DESC LIMIT ?1", nativeQuery = true)
    List<GameRecord> findTopScores(int limit);

    // 获取消消乐排行榜（只显示游戏模式为2的记录）
    @Query(value = "SELECT * FROM game_record WHERE game_mode = ?1 ORDER BY score DESC, game_date DESC LIMIT ?2", nativeQuery = true)
    List<GameRecord> findTopScoresByGameMode(int gameMode, int limit);

    // 获取今日最佳成绩
    @Query("SELECT gr FROM GameRecord gr WHERE DATE(gr.gameDate) = CURRENT_DATE ORDER BY gr.score DESC")
    List<GameRecord> findTodayBestScores();

    // 根据用户ID和游戏模式查询记录
    @Query(value = "SELECT * FROM game_record WHERE user_id = ?1 AND game_mode = ?2 ORDER BY game_date DESC", nativeQuery = true)
    List<GameRecord> findByUserIdAndGameMode(Integer userId, int gameMode);

    // 获取用户在特定游戏模式下的最高分
    @Query(value = "SELECT MAX(score) FROM game_record WHERE user_id = ?1 AND game_mode = ?2", nativeQuery = true)
    Integer findMaxScoreByUserIdAndGameMode(Integer userId, int gameMode);

    // 统计用户在特定游戏模式下的游戏次数
    @Query(value = "SELECT COUNT(*) FROM game_record WHERE user_id = ?1 AND game_mode = ?2", nativeQuery = true)
    Integer countByUserIdAndGameMode(Integer userId, int gameMode);

    // 获取答题游戏排行榜（按用户累计总分排名）
    @Query(value = "SELECT user_id, player_name, SUM(score) as total_score, COUNT(*) as game_count, MAX(score) as highest_score, " +
                   "SUM(correct_count) as total_correct, SUM(total_count) as total_questions, " +
                   "MAX(game_date) as last_game_date " +
                   "FROM game_record " +
                   "WHERE game_mode = 1 AND user_id IS NOT NULL " +
                   "GROUP BY user_id, player_name " +
                   "ORDER BY total_score DESC, game_count DESC " +
                   "LIMIT ?1", nativeQuery = true)
    List<Object[]> findQuizLeaderboardByTotalScore(int limit);

    // 获取答题游戏排行榜（按正确率排名）
    @Query(value = "SELECT user_id, player_name, SUM(score) as total_score, COUNT(*) as game_count, MAX(score) as highest_score, " +
                   "SUM(correct_count) as total_correct, SUM(total_count) as total_questions, " +
                   "MAX(game_date) as last_game_date " +
                   "FROM game_record " +
                   "WHERE game_mode = 1 AND user_id IS NOT NULL AND total_count > 0 " +
                   "GROUP BY user_id, player_name " +
                   "HAVING total_questions > 0 " +
                   "ORDER BY (SUM(correct_count) * 1.0 / NULLIF(SUM(total_count), 0)) DESC, total_score DESC " +
                   "LIMIT ?1", nativeQuery = true)
    List<Object[]> findQuizLeaderboardByAccuracy(int limit);

    // 获取消消乐排行榜（按用户累计总分排名）
    @Query(value = "SELECT user_id, player_name, SUM(score) as total_score, COUNT(*) as game_count, MAX(score) as highest_score, " +
                   "MAX(game_date) as last_game_date " +
                   "FROM game_record " +
                   "WHERE game_mode = 2 AND user_id IS NOT NULL " +
                   "GROUP BY user_id, player_name " +
                   "ORDER BY total_score DESC, game_count DESC " +
                   "LIMIT ?1", nativeQuery = true)
    List<Object[]> findMatch3LeaderboardByTotalScore(int limit);
}