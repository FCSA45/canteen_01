package com.example.demo01.service.impl;

import com.example.demo01.service.EmailService;

import com.example.demo01.utils.EmailUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 邮件服务实现类
 * 
 * @author AI Assistant
 * @since 2024-12-19
 */
@Slf4j
@Service
public class EmailServiceImpl implements EmailService {
    
    @Autowired
    private EmailUtils emailUtils;
    
    @Override
    @Async
    public boolean sendSuggestionReplyNotification(String recipientEmail, String suggestionTitle, String replyContent, String status) {
        log.info("发送建议回复通知邮件，收件人: {}, 建议标题: {}, 状态: {}", recipientEmail, suggestionTitle, status);
        try {
            String subject = "【GUET智慧食堂】您的建议有新回复";
            String htmlContent = emailUtils.buildSuggestionReplyNotification(suggestionTitle, replyContent, status);
            
            boolean result = emailUtils.sendHtmlEmail(recipientEmail, subject, htmlContent);
            
            if (result) {
                log.info("建议回复通知邮件发送成功，收件人: {}", recipientEmail);
            } else {
                log.error("建议回复通知邮件发送失败，收件人: {}", recipientEmail);
            }
            
            return result;
        } catch (Exception e) {
            log.error("发送建议回复通知邮件异常，收件人: {}, 错误: {}", recipientEmail, e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    @Async
    public boolean sendVerificationCode(String recipientEmail, String code) {
        log.info("发送验证码邮件，收件人: {}", recipientEmail);
        try {
            String subject = "【GUET智慧食堂管理系统】登录验证码";
            String htmlContent = emailUtils.buildVerificationCodeEmail(code);
            
            boolean result = emailUtils.sendHtmlEmail(recipientEmail, subject, htmlContent);
            
            if (result) {
                log.info("验证码邮件发送成功，收件人: {}", recipientEmail);
            } else {
                log.error("验证码邮件发送失败，收件人: {}", recipientEmail);
            }
            
            return result;
        } catch (Exception e) {
            log.error("发送验证码邮件异常，收件人: {}, 错误: {}", recipientEmail, e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    @Async
    public boolean sendNotification(String recipientEmail, String subject, String content) {
        log.info("发送通用通知邮件，收件人: {}, 主题: {}", recipientEmail, subject);
        try {
            // 为通用内容添加简单的HTML格式
            String htmlContent = buildSimpleHtmlContent(content);
            
            boolean result = emailUtils.sendHtmlEmail(recipientEmail, subject, htmlContent);
            
            if (result) {
                log.info("通用通知邮件发送成功，收件人: {}", recipientEmail);
            } else {
                log.error("通用通知邮件发送失败，收件人: {}", recipientEmail);
            }
            
            return result;
        } catch (Exception e) {
            log.error("发送通用通知邮件异常，收件人: {}, 错误: {}", recipientEmail, e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    @Async
    public boolean sendSuggestionStatusChangeNotification(String recipientEmail, String suggestionTitle, 
                                                         String oldStatus, String newStatus, String message) {
        log.info("发送建议状态变更通知，收件人: {}, 建议标题: {}, 状态变更: {} -> {}", 
                 recipientEmail, suggestionTitle, oldStatus, newStatus);
        try {
            String subject = "【GUET智慧食堂】建议处理状态更新";
            String content = buildStatusChangeContent(suggestionTitle, oldStatus, newStatus, message);
            
            boolean result = emailUtils.sendHtmlEmail(recipientEmail, subject, content);
            
            if (result) {
                log.info("建议状态变更通知邮件发送成功，收件人: {}", recipientEmail);
            } else {
                log.error("建议状态变更通知邮件发送失败，收件人: {}", recipientEmail);
            }
            
            return result;
        } catch (Exception e) {
            log.error("发送建议状态变更通知邮件异常，收件人: {}, 错误: {}", recipientEmail, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 构建简单HTML内容
     */
    private String buildSimpleHtmlContent(String content) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset=\"UTF-8\">");
        html.append("<title>GUET智慧食堂管理系统通知</title>");
        html.append("<style>");
        html.append("body { font-family: 'Microsoft YaHei', Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; background-color: #f5f5f5; }");
        html.append(".container { background: #fff; padding: 30px; border-radius: 10px; box-shadow: 0 4px 20px rgba(0,0,0,0.1); }");
        html.append(".header { text-align: center; margin-bottom: 30px; border-bottom: 2px solid #1E88E5; padding-bottom: 20px; }");
        html.append(".logo { font-size: 24px; font-weight: bold; color: #1E88E5; margin-bottom: 10px; }");
        html.append(".content { margin: 20px 0; line-height: 1.8; }");
        html.append(".footer { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; color: #666; font-size: 14px; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        html.append("<div class=\"container\">");
        html.append("<div class=\"header\">");
        html.append("<div class=\"logo\">🍽️ GUET智慧食堂</div>");
        html.append("<p>桂林电子科技大学智慧校园就餐系统</p>");
        html.append("</div>");
        html.append("<div class=\"content\">");
        html.append(content.replace("\n", "<br>"));
        html.append("</div>");
        html.append("<div class=\"footer\">");
        html.append("<p>此邮件由系统自动发送，请勿回复</p>");
        html.append("<p>© 2025 桂林电子科技大学智慧食堂</p>");
        html.append("</div>");
        html.append("</div>");
        html.append("</body>");
        html.append("</html>");
        return html.toString();
    }
    
    /**
     * 构建状态变更通知内容
     */
    private String buildStatusChangeContent(String suggestionTitle, String oldStatus, String newStatus, String message) {
        String oldStatusText = getStatusText(oldStatus);
        String newStatusText = getStatusText(newStatus);
        String newStatusColor = getStatusColor(newStatus);
        
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset=\"UTF-8\">");
        html.append("<title>GUET智慧食堂管理系统 - 建议状态更新</title>");
        html.append("<style>");
        html.append("body { font-family: 'Microsoft YaHei', Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; background-color: #f5f5f5; }");
        html.append(".container { background: #fff; padding: 30px; border-radius: 10px; box-shadow: 0 4px 20px rgba(0,0,0,0.1); }");
        html.append(".header { text-align: center; margin-bottom: 30px; border-bottom: 2px solid #1E88E5; padding-bottom: 20px; }");
        html.append(".logo { font-size: 24px; font-weight: bold; color: #1E88E5; margin-bottom: 10px; }");
        html.append(".suggestion-info { background: #f8f9fa; padding: 20px; border-radius: 8px; margin: 20px 0; }");
        html.append(".suggestion-title { font-size: 16px; font-weight: bold; color: #2c3e50; margin: 10px 0; }");
        html.append(".status-change { background: #e8f5e8; padding: 15px; border-radius: 6px; margin: 15px 0; }");
        html.append(".status { font-weight: bold; padding: 3px 8px; border-radius: 4px; background: rgba(0,0,0,0.05); }");
        html.append(".arrow { margin: 0 10px; color: #7f8c8d; }");
        html.append(".message-box { background: #fff3cd; border-left: 4px solid #ffc107; padding: 15px; margin: 15px 0; }");
        html.append(".footer { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; color: #666; font-size: 14px; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        html.append("<div class=\"container\">");
        html.append("<div class=\"header\">");
        html.append("<div class=\"logo\">🍽️ GUET智慧食堂管理系统</div>");
        html.append("<p>桂林电子科技大学智慧校园就餐系统</p>");
        html.append("</div>");
        html.append("<h2>建议处理状态更新</h2>");
        html.append("<div class=\"suggestion-info\">");
        html.append("<h3>建议标题</h3>");
        html.append("<p class=\"suggestion-title\">").append(suggestionTitle).append("</p>");
        html.append("<div class=\"status-change\">");
        html.append("<span class=\"status\">").append(oldStatusText).append("</span>");
        html.append("<span class=\"arrow\">→</span>");
        html.append("<span class=\"status\" style=\"color: ").append(newStatusColor).append(";\">").append(newStatusText).append("</span>");
        html.append("</div>");
        html.append("</div>");
        if (message != null && !message.trim().isEmpty()) {
            html.append("<div class=\"message-box\">");
            html.append("<h3>处理说明</h3>");
            html.append("<p>").append(message).append("</p>");
            html.append("</div>");
        }
        html.append("<div class=\"footer\">");
        html.append("<p>此邮件由系统自动发送，请勿回复</p>");
        html.append("<p>© 2025 桂林电子科技大学智慧食堂管理系统</p>");
        html.append("</div>");
        html.append("</div>");
        html.append("</body>");
        html.append("</html>");
        return html.toString();
    }
    
    /**
     * 获取状态文本
     */
    private String getStatusText(String status) {
        switch (status.toLowerCase()) {
            case "pending": return "待处理";
            case "processing": return "处理中";
            case "resolved": return "已解决";
            case "rejected": return "已拒绝";
            default: return status;
        }
    }
    
    /**
     * 获取状态颜色
     */
    private String getStatusColor(String status) {
        switch (status.toLowerCase()) {
            case "pending": return "#f39c12";
            case "processing": return "#3498db";
            case "resolved": return "#27ae60";
            case "rejected": return "#e74c3c";
            default: return "#7f8c8d";
        }
    }
} 