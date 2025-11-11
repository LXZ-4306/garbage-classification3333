package org.example.garbageclassification.service;

import org.example.garbageclassification.entity.Category;
import org.example.garbageclassification.entity.GarbageItem;
import org.example.garbageclassification.entity.GameRecord;
import org.example.garbageclassification.repository.CategoryRepository;
import org.example.garbageclassification.repository.GarbageItemRepository;
import org.example.garbageclassification.repository.GameRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class GameService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private GarbageItemRepository garbageItemRepository;

    @Autowired
    private GameRecordRepository gameRecordRepository;

    // 获取所有分类
    public List<Category> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();

        // 如果数据库没有分类数据，返回模拟分类
        if (categories.isEmpty()) {
            System.out.println("⚠️ 数据库中没有分类数据，返回模拟分类");
            return getMockCategories();
        }

        return categories;
    }

    // 获取随机题目（支持指定难度或不指定难度）
    public List<GarbageItem> getRandomQuestions(Integer difficulty, int count) {
        System.out.println("🎯 获取随机问题: difficulty=" + difficulty + ", count=" + count);

        List<Object[]> results;

        // 如果未指定难度（difficulty为null或0），从所有题目中随机选择
        if (difficulty == null || difficulty <= 0) {
            results = garbageItemRepository.findRandomQuestionsAnyDifficulty(count);
            System.out.println("🎲 从所有难度中随机选择题目");
        } else {
            // 检查指定难度的题目数量
            Long availableCount = garbageItemRepository.countByDifficulty(difficulty);
            System.out.println("📊 难度 " + difficulty + " 的题目数量: " + availableCount);

            if (availableCount == 0 || availableCount < count) {
                System.out.println("⚠️ 指定难度的题目数量不足，从所有难度中随机选择");
                results = garbageItemRepository.findRandomQuestionsAnyDifficulty(count);
            } else {
                results = garbageItemRepository.findRandomQuestions(difficulty, count);
            }
        }

        // 如果数据库没有数据，返回模拟数据
        if (results == null || results.isEmpty()) {
            System.out.println("⚠️ 数据库中没有垃圾物品数据，返回模拟数据");
            return getMockQuestions(count);
        }

        List<GarbageItem> questions = convertToGarbageItemList(results);
        System.out.println("✅ 从数据库获取到 " + questions.size() + " 个随机问题");
        return questions;
    }

    // 保存游戏记录
    public GameRecord saveGameRecord(GameRecord record) {
        return gameRecordRepository.save(record);
    }

    // 获取用户游戏记录
    public List<GameRecord> getUserRecords(Integer userId) {
        return gameRecordRepository.findByUserIdOrderByGameDateDesc(userId);
    }

    // 转换查询结果为GarbageItem对象
    private List<GarbageItem> convertToGarbageItemList(List<Object[]> results) {
        List<GarbageItem> questions = new ArrayList<>();

        for (Object[] result : results) {
            GarbageItem item = new GarbageItem();
            item.setItemId((Integer) result[0]);
            item.setItemName((String) result[1]);
            item.setImageUrl((String) result[2]);
            item.setExplanation((String) result[3]);
            item.setDifficultyLevel((Integer) result[4]);
            item.setCategoryId((Integer) result[5]);
            item.setCategoryName((String) result[6]);
            item.setColor((String) result[7]);
            questions.add(item);
        }

        return questions;
    }

    // 模拟分类数据
    private List<Category> getMockCategories() {
        List<Category> categories = new ArrayList<>();

        Category cat1 = new Category();
        cat1.setCategoryId(1);
        cat1.setCategoryName("可回收垃圾");
        cat1.setColor("#4CAF50");
        cat1.setDescription("可循环利用的废弃物");
        categories.add(cat1);

        Category cat2 = new Category();
        cat2.setCategoryId(2);
        cat2.setCategoryName("有害垃圾");
        cat2.setColor("#f44336");
        cat2.setDescription("对健康或环境造成危害的废弃物");
        categories.add(cat2);

        Category cat3 = new Category();
        cat3.setCategoryId(3);
        cat3.setCategoryName("厨余垃圾");
        cat3.setColor("#ff9800");
        cat3.setDescription("易腐烂的厨房废弃物");
        categories.add(cat3);

        Category cat4 = new Category();
        cat4.setCategoryId(4);
        cat4.setCategoryName("其他垃圾");
        cat4.setColor("#9e9e9e");
        cat4.setDescription("不属于以上三类的废弃物");
        categories.add(cat4);

        return categories;
    }

    // 模拟问题数据
    private List<GarbageItem> getMockQuestions(int count) {
        List<GarbageItem> mockQuestions = new ArrayList<>();

        // 模拟数据 - 确保属性名与GarbageItem实体类一致
        Object[][] mockData = {
                {1, "塑料瓶", 1, "", 1, "塑料容器可以回收再利用", "可回收垃圾", "#4CAF50"},
                {2, "电池", 2, "", 1, "含有重金属，对环境有害", "有害垃圾", "#f44336"},
                {3, "剩饭剩菜", 3, "", 1, "易腐烂的厨房垃圾", "厨余垃圾", "#ff9800"},
                {4, "卫生纸", 4, "", 1, "污染的纸张，不可回收", "其他垃圾", "#9e9e9e"},
                {5, "玻璃瓶", 1, "", 1, "玻璃制品可以回收", "可回收垃圾", "#4CAF50"},
                {6, "过期药品", 2, "", 1, "化学药品需要特殊处理", "有害垃圾", "#f44336"},
                {7, "果皮", 3, "", 1, "水果残余，易腐烂", "厨余垃圾", "#ff9800"},
                {8, "塑料袋", 4, "", 1, "污染的塑料制品", "其他垃圾", "#9e9e9e"},
                {9, "报纸", 1, "", 1, "干净的纸张可以回收", "可回收垃圾", "#4CAF50"},
                {10, "荧光灯管", 2, "", 1, "含有汞等有害物质", "有害垃圾", "#f44336"}
        };

        for (int i = 0; i < Math.min(count, mockData.length); i++) {
            GarbageItem item = new GarbageItem();
            item.setItemId((Integer) mockData[i][0]);
            item.setItemName((String) mockData[i][1]);
            item.setCategoryId((Integer) mockData[i][2]);
            item.setImageUrl((String) mockData[i][3]);
            item.setDifficultyLevel((Integer) mockData[i][4]);
            item.setExplanation((String) mockData[i][5]);
            item.setCategoryName((String) mockData[i][6]);
            item.setColor((String) mockData[i][7]);
            mockQuestions.add(item);
        }

        System.out.println("🎲 生成 " + mockQuestions.size() + " 个模拟问题");
        return mockQuestions;
    }
}