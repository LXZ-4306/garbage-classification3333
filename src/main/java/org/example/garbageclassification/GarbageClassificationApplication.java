package org.example.garbageclassification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GarbageClassificationApplication {
    public static void main(String[] args) {
        SpringApplication.run(GarbageClassificationApplication.class, args);
        
        // 使用分隔线使输出更明显
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🎉 垃圾分类游戏后端服务启动成功！");
        System.out.println("📖 API文档: http://localhost:8081");
        System.out.println("=".repeat(60) + "\n");
    }
}