package org.example.garbageclassification.repository;

import org.example.garbageclassification.entity.GarbageItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GarbageItemRepository extends JpaRepository<GarbageItem, Integer> {

    // 使用原生SQL查询随机题目（指定难度）
    @Query(value = "SELECT gi.item_id, gi.item_name, gi.image_url, gi.explanation, " +
            "gi.difficulty_level, gc.category_id, gc.category_name, gc.color " +
            "FROM garbage_item gi " +
            "JOIN garbage_category gc ON gi.category_id = gc.category_id " +
            "WHERE gi.difficulty_level = :difficulty " +
            "ORDER BY RAND() LIMIT :count", nativeQuery = true)
    List<Object[]> findRandomQuestions(@Param("difficulty") int difficulty, @Param("count") int count);

    // 使用原生SQL查询随机题目（不指定难度，从所有题目中随机）
    @Query(value = "SELECT gi.item_id, gi.item_name, gi.image_url, gi.explanation, " +
            "gi.difficulty_level, gc.category_id, gc.category_name, gc.color " +
            "FROM garbage_item gi " +
            "JOIN garbage_category gc ON gi.category_id = gc.category_id " +
            "ORDER BY RAND() LIMIT :count", nativeQuery = true)
    List<Object[]> findRandomQuestionsAnyDifficulty(@Param("count") int count);

    // 统计指定难度的题目数量
    @Query(value = "SELECT COUNT(*) FROM garbage_item WHERE difficulty_level = :difficulty", nativeQuery = true)
    Long countByDifficulty(@Param("difficulty") int difficulty);

    // 统计所有题目数量
    @Query(value = "SELECT COUNT(*) FROM garbage_item", nativeQuery = true)
    Long countAll();

    // 根据名称查找
    Optional<GarbageItem> findByItemName(String itemName);
}