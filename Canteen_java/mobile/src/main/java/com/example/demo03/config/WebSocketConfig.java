package com.example.demo03.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * WebSocket配置类
 * 用于支持订单实时监听功能
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    
    /**
     * 注册WebSocket处理器
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册订单监听WebSocket处理器
        registry.addHandler(new OrderWebSocketHandler(), "/ws/orders")
                .setAllowedOrigins("*"); // 允许跨域
        
        // 注册新订单监听WebSocket处理器
        registry.addHandler(new NewOrderWebSocketHandler(), "/ws/new-orders")
                .setAllowedOrigins("*");
    }
    
    /**
     * ServerEndpointExporter Bean
     * 用于支持@ServerEndpoint注解
     */
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
} 