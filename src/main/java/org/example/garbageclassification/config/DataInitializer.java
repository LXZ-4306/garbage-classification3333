package org.example.garbageclassification.config;

import jakarta.annotation.PostConstruct;
import org.example.garbageclassification.entity.Category;
import org.example.garbageclassification.entity.GarbageItem;
import org.example.garbageclassification.repository.CategoryRepository;
import org.example.garbageclassification.repository.GarbageItemRepository;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 数据初始化组件
 * 确保数据库中有初始数据
 */
@Component
public class DataInitializer {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private GarbageItemRepository garbageItemRepository;

    @Autowired
    private EntityManager entityManager;

    @PostConstruct
    @Transactional
    public void initialize() {
        try {
            // 只检查数据，不自动初始化
            // 数据应该通过DBeaver手动管理
            long categoryCount = categoryRepository.count();
            long itemCount = garbageItemRepository.count();
            
            if (categoryCount == 0 && itemCount == 0) {
                System.out.println("⚠️ 数据库中没有数据，请使用DBeaver手动添加数据");
                System.out.println("   需要创建：");
                System.out.println("   1. garbage_category 表的4个分类记录");
                System.out.println("   2. garbage_item 表的垃圾物品记录");
            } else {
                System.out.println("✅ 从数据库读取数据：");
                System.out.println("   - 分类数量: " + categoryCount);
                System.out.println("   - 垃圾物品数量: " + itemCount);
            }
        } catch (Exception e) {
            System.err.println("❌ 检查数据库数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 以下方法已注释，数据现在由DBeaver手动管理
    // 如果需要，可以在DBeaver中执行SQL语句来添加数据
}

