package com.example.demo01.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域配置类
 * 用于配置前后端分离部署时的跨域访问
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                // 允许的源域名 - 包括开发环境和生产环境
                .allowedOriginPatterns(
                    "http://localhost:*",           // 开发环境
                    "http://127.0.0.1:*",           // 本地环境  
                    "http://60.205.136.133:*",      // 生产服务器
                    "http://60.205.136.133",        // 生产服务器（默认端口）
                    "https://60.205.136.133:*",     // HTTPS
                    "https://60.205.136.133"        // HTTPS（默认端口）
                )
                // 允许的HTTP方法
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                // 允许的请求头
                .allowedHeaders("*")
                // 允许携带认证信息（如cookies、Authorization头）
                .allowCredentials(true)
                // 预检请求的有效期（秒）
                .maxAge(3600)
                // 暴露给前端的响应头
                .exposedHeaders(
                    "Access-Control-Allow-Origin",
                    "Access-Control-Allow-Credentials",
                    "Access-Control-Allow-Methods",
                    "Access-Control-Allow-Headers",
                    "Access-Control-Max-Age",
                    "Content-Disposition",
                    "Content-Type",
                    "Content-Length"
                );
    }

    /**
     * 配置跨域配置源（备用配置方式）
     * @return CorsConfigurationSource
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // 允许的源域名
        configuration.addAllowedOriginPattern("http://localhost:*");
        configuration.addAllowedOriginPattern("http://127.0.0.1:*");
        configuration.addAllowedOriginPattern("http://60.205.136.133:*");
        configuration.addAllowedOriginPattern("http://60.205.136.133");
        configuration.addAllowedOriginPattern("https://60.205.136.133:*");
        configuration.addAllowedOriginPattern("https://60.205.136.133");
        
        // 允许的HTTP方法
        configuration.addAllowedMethod("*");
        
        // 允许的请求头
        configuration.addAllowedHeader("*");
        
        // 允许携带认证信息
        configuration.setAllowCredentials(true);
        
        // 预检请求的有效期
        configuration.setMaxAge(3600L);
        
        // 暴露给前端的响应头
        configuration.addExposedHeader("Content-Disposition");
        configuration.addExposedHeader("Content-Type");
        configuration.addExposedHeader("Content-Length");
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
} 