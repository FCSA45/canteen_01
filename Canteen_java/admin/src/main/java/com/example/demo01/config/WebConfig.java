package com.example.demo01.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类，处理跨域请求
 * 
 * @author Admin
 * @since 2024-12-20
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    /**
     * 配置跨域请求
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        log.info("正在配置CORS跨域访问策略...");
        
        registry.addMapping("/**")
                // 允许具体的前端域名和端口
                .allowedOrigins(
                    "http://localhost:3000",  // React默认端口
                    "http://localhost:3001", 
                    "http://localhost:3002",  // 前端当前端口
                    "http://localhost:5173",  // Vite默认端口
                    "http://localhost:8080",  // Vue CLI默认端口
                    "http://127.0.0.1:3000",
                    "http://127.0.0.1:3001",
                    "http://127.0.0.1:3002",
                    "http://127.0.0.1:5173",
                    "http://127.0.0.1:8080",
                    // 生产环境域名
                    "http://60.205.136.133",     // 生产服务器
                    "http://60.205.136.133:80",  // 生产服务器显式端口
                    "http://003428.top",         // 用户访问域名
                    "https://003428.top",        // HTTPS版本
                    "https://60.205.136.133",    // HTTPS生产服务器
                    "https://60.205.136.133:443" // HTTPS显式端口
                )
                // 同时保留模式匹配作为备选
                .allowedOriginPatterns(
                    "http://localhost:*",        // 允许localhost的所有端口
                    "http://127.0.0.1:*",        // 允许127.0.0.1的所有端口
                    "http://60.205.136.133:*",   // 生产服务器所有端口
                    "https://60.205.136.133:*",  // HTTPS生产服务器所有端口
                    "http://*.003428.top",       // 003428.top及其子域名
                    "https://*.003428.top"       // HTTPS版本
                )
                // 允许所有HTTP方法，特别是OPTIONS预检请求
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD")
                // 允许所有请求头
                .allowedHeaders("*")
                // 允许携带认证信息（cookies、authorization headers等）
                .allowCredentials(true)
                // 暴露的响应头，前端可以访问
                .exposedHeaders(
                    "Access-Control-Allow-Origin",
                    "Access-Control-Allow-Credentials", 
                    "Content-Disposition", 
                    "Content-Type", 
                    "Content-Length", 
                    "Authorization",
                    "X-Total-Count"
                ) 
                // 预检请求的有效期，单位为秒（2小时）
                .maxAge(7200);
                
        log.info("CORS配置完成:");
        log.info("  - 允许的源: localhost:3000-3002, 5173, 8080, 127.0.0.1:*, 60.205.136.133:*, 003428.top");
        log.info("  - 允许的方法: GET, POST, PUT, DELETE, OPTIONS, PATCH, HEAD");
        log.info("  - 允许携带认证信息: true");
        log.info("  - 预检请求缓存时间: 7200秒");
    }
} 