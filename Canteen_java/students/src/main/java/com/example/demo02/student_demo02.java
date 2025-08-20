package com.example.demo02;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@SpringBootApplication
@MapperScan("com.example.demo02.mapper") // 指定Mapper接口所在的包
@ComponentScan(basePackages = {
    "com.example.demo02",    // 当前模块包
    "com.sms",               // 阿里云短信配置包
    "com.utils",             // 通用工具包
    "com.result",            // 结果处理包
    "com.exception",         // 异常处理包
    "com.minio",             // Minio文件存储服务包
    "com.entity"             // 实体类包
})
public class student_demo02 {
    public static void main(String[] args) {
        SpringApplication.run(student_demo02.class,args);
        System.out.println("=================================");
        System.out.println("学生端启动成功！");
        System.out.println("端口: 8080");
        System.out.println("接口文档: http://localhost:8080/student/doc.html");
        System.out.println("=================================");
    }

    /**
     * RestTemplate Bean配置 - 解决StudentNotificationsController依赖注入问题
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /**
     * 全局跨域配置 - 备用配置，主要配置在CorsConfig和SecurityConfig中
     * 保留此配置以确保在Security配置失效时仍有CORS支持
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**") // 对所有路径生效
                        .allowedOriginPatterns(
                            "*", // 通配符兜底
                            "http://localhost:*",
                            "http://127.0.0.1:*", 
                            "http://60.205.136.133:*",
                            "http://003428.top",
                            "https://003428.top",
                            "http://www.003428.top",
                            "https://www.003428.top"
                        ) // 明确指定允许的域名
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH") // 允许的HTTP方法
                        .allowedHeaders("*") // 允许所有请求头
                        .allowCredentials(true) // 允许携带认证信息
                        .maxAge(3600); // 预检请求的缓存时间（秒）
            }
        };
    }
}