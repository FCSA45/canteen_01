package com.example.demo01.service;

/**
 * 邮件服务接口
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
public interface EmailService {
    
    /**
     * 发送建议回复通知邮件
     * @param recipientEmail 收件人邮箱
     * @param suggestionTitle 建议标题
     * @param replyContent 回复内容
     * @param status 处理状态
     * @return 发送结果
     */
    boolean sendSuggestionReplyNotification(String recipientEmail, String suggestionTitle, String replyContent, String status);
    
    /**
     * 发送验证码邮件
     * @param recipientEmail 收件人邮箱
     * @param code 验证码
     * @return 发送结果
     */
    boolean sendVerificationCode(String recipientEmail, String code);
    
    /**
     * 发送通用通知邮件
     * @param recipientEmail 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     * @return 发送结果
     */
    boolean sendNotification(String recipientEmail, String subject, String content);
    
    /**
     * 发送建议处理状态变更通知
     * @param recipientEmail 收件人邮箱
     * @param suggestionTitle 建议标题
     * @param oldStatus 原状态
     * @param newStatus 新状态
     * @param message 附加消息
     * @return 发送结果
     */
    boolean sendSuggestionStatusChangeNotification(String recipientEmail, String suggestionTitle, 
                                                  String oldStatus, String newStatus, String message);
} 