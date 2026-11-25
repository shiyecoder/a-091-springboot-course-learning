package com.onlinelearning;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 在线课程学习平台 - 启动类
 * 基于多模态交互的在线课程学习平台设计与实现
 */
@SpringBootApplication
@MapperScan("com.onlinelearning.mapper")
public class OnlineLearningApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineLearningApplication.class, args);
        System.out.println("========================================");
        System.out.println("  在线课程学习平台启动成功！");
        System.out.println("  后端地址: http://localhost:8081");
        System.out.println("========================================");
    }
}
