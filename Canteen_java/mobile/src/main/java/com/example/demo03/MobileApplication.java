package com.example.demo03;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 窗口阿姨端启动类
 */
@SpringBootApplication
@MapperScan("com.example.demo03.mapper")
@ComponentScan(basePackages = {
    "com.example.demo03",  // 扫描当前模块
    "com.minio"            // 扫描common模块中的MinIO服务
})
@EnableAsync  // 启用异步支持，用于自动接单功能
public class MobileApplication {
    public static void main(String[] args) {
        SpringApplication.run(MobileApplication.class, args);
        System.out.println("=================================");
        System.out.println("窗口阿姨端启动成功！");
        System.out.println("端口: 8084");
        System.out.println("接口文档: http://localhost:8082/mobile/doc.html");
        System.out.println("=================================");
    }
} 