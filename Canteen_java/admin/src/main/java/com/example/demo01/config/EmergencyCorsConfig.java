package com.example.demo01.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.Collections;

/**
 * 紧急CORS配置 - 开发环境专用
 * 使用最宽松的CORS设置确保开发期间不会有跨域问题
 * 
 * @author Admin
 * @since 2025-01-21
 */
@Slf4j
@Configuration
@Profile({"dev", "local"})  // 不包括default，让生产环境使用WebConfig
public class EmergencyCorsConfig {

    @Bean(name = "emergencyCorsFilter")
    @Primary
    public CorsFilter emergencyCorsFilter() {
        log.info("🌐 初始化紧急CORS过滤器（开发环境）");
        
        CorsConfiguration config = new CorsConfiguration();
        
        // 明确允许的前端域名
        config.setAllowCredentials(true);
        config.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",
            "http://localhost:3001", 
            "http://localhost:3002",
            "http://localhost:5173",
            "http://localhost:8080",
            "http://127.0.0.1:3000",
            "http://127.0.0.1:3001",
            "http://127.0.0.1:3002",
            "http://127.0.0.1:5173",
            "http://127.0.0.1:8080"
        ));
        
        // 允许所有HTTP方法
        config.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD", "TRACE"
        ));
        
        // 允许所有请求头
        config.setAllowedHeaders(Arrays.asList(
            "*",
            "Content-Type",
            "Authorization",
            "X-Requested-With",
            "Accept",
            "Origin",
            "Access-Control-Request-Method",
            "Access-Control-Request-Headers",
            "Cache-Control",
            "Pragma"
        ));
        
        // 暴露所有响应头
        config.setExposedHeaders(Arrays.asList(
            "Access-Control-Allow-Origin",
            "Access-Control-Allow-Credentials",
            "Access-Control-Allow-Methods",
            "Access-Control-Allow-Headers",
            "Access-Control-Max-Age",
            "Content-Disposition",
            "Content-Type",
            "Content-Length",
            "Authorization",
            "X-Total-Count",
            "Cache-Control",
            "Pragma"
        ));
        
        // 预检请求缓存时间（1小时）
        config.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        
        log.info("🚀 紧急CORS配置完成 - 支持端口: 3000-3002, 5173, 8080（开发环境）");
        
        return new CorsFilter(source);
    }
} 