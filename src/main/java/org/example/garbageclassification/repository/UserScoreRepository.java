package org.example.garbageclassification.repository;

import org.example.garbageclassification.entity.UserScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserScoreRepository extends JpaRepository<UserScore, Integer> {

    /**
     * 根据用户ID查找
     */
    Optional<UserScore> findByUserId(Integer userId);

    /**
     * 根据玩家名称查找
     */
    Optional<UserScore> findByPlayerName(String playerName);

    /**
     * 获取积分排行榜
     */
    @Query(value = "SELECT * FROM user_score ORDER BY total_score DESC, updated_at DESC LIMIT ?1", nativeQuery = true)
    List<UserScore> findTopScoresByTotalScore(int limit);

    /**
     * 获取单局最高分排行榜
     */
    @Query(value = "SELECT * FROM user_score ORDER BY highest_score DESC, updated_at DESC LIMIT ?1", nativeQuery = true)
    List<UserScore> findTopScoresByHighestScore(int limit);
}

