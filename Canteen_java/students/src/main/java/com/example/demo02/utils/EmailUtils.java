package com.example.demo02.utils;

import com.example.demo02.config.EmailConfig;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Properties;

/**
 * 邮件发送工具类
 * 使用QQ邮箱SMTP服务发送验证码
 */
@Slf4j
@Component
public class EmailUtils {
    
    @Autowired
    private EmailConfig emailConfig;
    
    /**
     * 发送邮箱验证码
     * @param recipientEmail 收件人邮箱
     * @param code 验证码
     * @return 发送是否成功
     */
    public boolean sendVerificationCode(String recipientEmail, String code) {
        try {
            // 配置SMTP服务器属性
            Properties props = new Properties();
            props.put("mail.smtp.host", emailConfig.getSmtpHost());
            props.put("mail.smtp.port", emailConfig.getSmtpPort());
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");
            
            // 创建认证器
            Authenticator authenticator = new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(emailConfig.getSenderEmail(), emailConfig.getAuthCode());
                }
            };
            
            // 创建会话
            Session session = Session.getInstance(props, authenticator);
            // 可以开启调试模式查看发送过程
            session.setDebug(true);
            
            // 创建邮件消息
            MimeMessage message = new MimeMessage(session);
            
            // 设置发件人
            message.setFrom(new InternetAddress(emailConfig.getSenderEmail(), emailConfig.getSenderName()));
            
            // 设置收件人
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
            
            // 设置邮件主题
            message.setSubject("GUET智慧食堂 - 登录验证码", "UTF-8");
            
            // 设置邮件内容（HTML格式）
            String htmlContent = buildEmailContent(code);
            message.setContent(htmlContent, "text/html; charset=UTF-8");
            
            // 发送邮件
            Transport.send(message);
            
            log.info("邮箱验证码发送成功: {} -> {}", emailConfig.getSenderEmail(), recipientEmail);
            return true;
            
        } catch (Exception e) {
            log.error("邮箱验证码发送失败: {} -> {}, 错误: {}", emailConfig.getSenderEmail(), recipientEmail, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 构建邮件内容（HTML格式）
     * @param code 验证码
     * @return HTML邮件内容
     */
    private String buildEmailContent(String code) {
        StringBuilder content = new StringBuilder();
        content.append("<!DOCTYPE html>");
        content.append("<html>");
        content.append("<head>");
        content.append("<meta charset=\"UTF-8\">");
        content.append("<title>GUET智慧食堂验证码</title>");
        content.append("<style>");
        content.append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; }");
        content.append(".container { background: #f9f9f9; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
        content.append(".header { text-align: center; margin-bottom: 30px; }");
        content.append(".logo { font-size: 24px; font-weight: bold; color: #1E88E5; margin-bottom: 10px; }");
        content.append(".code-box { background: #fff; border: 2px solid #1E88E5; border-radius: 8px; padding: 20px; text-align: center; margin: 20px 0; }");
        content.append(".code { font-size: 32px; font-weight: bold; color: #1E88E5; letter-spacing: 5px; margin: 10px 0; }");
        content.append(".warning { color: #f44336; font-size: 14px; margin-top: 20px; }");
        content.append(".footer { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; color: #666; font-size: 14px; }");
        content.append("</style>");
        content.append("</head>");
        content.append("<body>");
        content.append("<div class=\"container\">");
        content.append("<div class=\"header\">");
        content.append("<div class=\"logo\">🍽️ GUET智慧食堂</div>");
        content.append("<p>桂林电子科技大学智慧校园就餐系统</p>");
        content.append("</div>");
        content.append("<h2>登录验证码</h2>");
        content.append("<p>您好！您正在登录GUET智慧食堂系统，您的验证码是：</p>");
        content.append("<div class=\"code-box\">");
        content.append("<p>验证码</p>");
        content.append("<div class=\"code\">").append(code).append("</div>");
        content.append("<p>请在5分钟内使用</p>");
        content.append("</div>");
        content.append("<div class=\"warning\">");
        content.append("⚠️ 重要提醒：");
        content.append("<ul>");
        content.append("<li>验证码5分钟内有效，请尽快使用</li>");
        content.append("<li>请勿将验证码泄露给他人</li>");
        content.append("<li>如果不是您本人操作，请忽略此邮件</li>");
        content.append("</ul>");
        content.append("</div>");
        content.append("<div class=\"footer\">");
        content.append("<p>此邮件由系统自动发送，请勿回复</p>");
        content.append("<p>© 2025 桂林电子科技大学智慧食堂</p>");
        content.append("</div>");
        content.append("</div>");
        content.append("</body>");
        content.append("</html>");
        return content.toString();
    }
} 