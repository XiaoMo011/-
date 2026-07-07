package com.recommend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 推荐系统启动类
 *
 * 通俗理解：这是整个后端程序的入口，运行main方法就启动了整个Web服务
 */
@SpringBootApplication
@MapperScan("com.recommend.mapper")
public class RecommendApplication {
    public static void main(String[] args) {
        SpringApplication.run(RecommendApplication.class, args);
        System.out.println("========================================");
        System.out.println("  推荐系统后端启动成功！");
        System.out.println("  API地址: http://localhost:8080");
        System.out.println("========================================");
    }
}
