package com.example.demo02.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Spring Security配置类
 * 主要用于处理CORS跨域配置与Security的协同工作
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * 配置Security过滤链，确保CORS配置正确工作
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 启用CORS并禁用CSRF
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            
            // 配置会话管理为无状态（适合JWT）
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // 配置请求授权
            .authorizeHttpRequests(authorize -> authorize
                // 允许所有OPTIONS预检请求
                .requestMatchers("OPTIONS", "/**").permitAll()
                
                // 允许接口文档访问
                .requestMatchers("/student/doc.html", "/student/v3/api-docs/**", "/student/swagger-ui/**").permitAll()
                
                // 允许文件上传接口访问（不需要认证）
                .requestMatchers("/student/upload/**").permitAll()
                .requestMatchers("/upload/**").permitAll()
                
                // 允许所有API请求（学生端开放访问）
                .requestMatchers("/student/api/**").permitAll()
                .requestMatchers("/api/**").permitAll()
                
                // 其他请求需要认证
                .anyRequest().authenticated()
            );

        return http.build();
    }

    /**
     * CORS配置源 - 与CorsConfig保持一致但优先级更高
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // 允许的源 - 明确指定生产环境域名
        configuration.setAllowedOriginPatterns(Arrays.asList(
            "*",  // 通配符兜底
            "http://localhost:*",
            "http://127.0.0.1:*", 
            "http://60.205.136.133:*",
            "http://003428.top",
            "https://003428.top",
            "http://www.003428.top",
            "https://www.003428.top"
        ));
        
        // 允许的HTTP方法
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        
        // 允许的请求头
        configuration.setAllowedHeaders(Arrays.asList("*"));
        
        // 允许携带凭证
        configuration.setAllowCredentials(true);
        
        // 预检请求的缓存时间
        configuration.setMaxAge(3600L);
        
        // 暴露的响应头
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
} 