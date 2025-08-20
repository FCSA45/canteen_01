package com.example.demo02.service.impl;

import com.example.demo02.service.EmailCodeService;
import com.example.demo02.utils.EmailUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 邮箱验证码服务实现类
 */
@Slf4j
@Service
public class EmailCodeServiceImpl implements EmailCodeService {
    
    @Autowired
    private EmailUtils emailUtils;
    
    // 用于存储验证码的内存映射 (实际生产环境建议使用Redis)
    private final Map<String, CodeInfo> codeStore = new ConcurrentHashMap<>();
    
    // 定时清理过期验证码的执行器
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    
    /**
     * 验证码信息内部类
     */
    private static class CodeInfo {
        private final String code;
        private final long expireTime;
        
        public CodeInfo(String code, long expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
        
        public String getCode() {
            return code;
        }
    }
    
    @Override
    public boolean sendEmailCode(String email) {
        try {
            // 生成6位数字验证码
            String code = generateCode();
            
            // 设置5分钟过期时间
            long expireTime = System.currentTimeMillis() + 5 * 60 * 1000;
            
            // 存储验证码
            codeStore.put(email, new CodeInfo(code, expireTime));
            
            // 异步发送邮件
            scheduler.execute(() -> {
                try {
                    boolean sent = emailUtils.sendVerificationCode(email, code);
                    if (sent) {
                        log.info("邮箱验证码发送成功: {}", email);
                    } else {
                        log.error("邮箱验证码发送失败: {}", email);
                    }
                } catch (Exception e) {
                    log.error("邮箱验证码发送异常: {}, 错误: {}", email, e.getMessage());
                }
            });
            
            // 定时清理过期验证码
            scheduler.schedule(() -> {
                CodeInfo codeInfo = codeStore.get(email);
                if (codeInfo != null && codeInfo.isExpired()) {
                    codeStore.remove(email);
                }
            }, 5, TimeUnit.MINUTES);
            
            return true;
        } catch (Exception e) {
            log.error("发送邮箱验证码失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean verifyEmailCode(String email, String code) {
        CodeInfo codeInfo = codeStore.get(email);
        
        if (codeInfo == null) {
            log.warn("验证码不存在: {}", email);
            return false;
        }
        
        if (codeInfo.isExpired()) {
            log.warn("验证码已过期: {}", email);
            codeStore.remove(email);
            return false;
        }
        
        boolean isValid = codeInfo.getCode().equals(code);
        if (isValid) {
            log.info("邮箱验证码验证成功: {}", email);
            // 验证成功后清除验证码
            codeStore.remove(email);
        } else {
            log.warn("邮箱验证码验证失败: {}", email);
        }
        
        return isValid;
    }
    
    @Override
    public void clearEmailCode(String email) {
        codeStore.remove(email);
        log.info("清除邮箱验证码: {}", email);
    }
    
    /**
     * 生成6位数字验证码
     */
    private String generateCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }
} 