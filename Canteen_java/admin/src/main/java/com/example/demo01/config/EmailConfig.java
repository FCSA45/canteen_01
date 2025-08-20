package com.example.demo01.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

/**
 * 邮件配置类
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "email")
public class EmailConfig {
    
    /**
     * 发件人邮箱地址
     */
    private String senderEmail = "2380567063@qq.com";
    
    /**
     * 发件人邮箱授权码
     */
    private String authCode = "nhziwrphkbqldhgi";
    
    /**
     * SMTP服务器地址
     */
    private String smtpHost = "smtp.qq.com";
    
    /**
     * SMTP端口
     */
    private int smtpPort = 465;
    
    /**
     * 发件人显示名称
     */
    private String senderName = "GUET智慧食堂管理后台";
} 