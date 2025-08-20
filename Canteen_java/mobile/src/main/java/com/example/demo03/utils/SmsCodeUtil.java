package com.example.demo03.utils;

import com.example.demo03.constant.RedisConstant;
import com.example.demo03.service.SmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 短信验证码工具类
 */
@Component
public class SmsCodeUtil {

    private static final Logger logger = LoggerFactory.getLogger(SmsCodeUtil.class);

    @Autowired(required = false)
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private SmsService smsService;

    // 内存存储备选方案
    private static final Map<String, CodeInfo> memoryCache = new ConcurrentHashMap<>();
    private static final long CODE_EXPIRE_TIME = 1 * 60 * 1000; // 1分钟过期时间（毫秒）

    /**
     * 内存中存储的验证码信息
     */
    private static class CodeInfo {
        private final String code;
        private final long expireTime;

        public CodeInfo(String code, long expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }

        public String getCode() {
            return code;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }

    /**
     * 生成6位数字验证码
     */
    public synchronized String generateCode(String phone) {
        // 检查发送频率限制
        if (checkSendFrequency(phone)) {
            throw new RuntimeException("发送频率过高，请稍后再试");
        }

        // 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(999999));
        logger.info("=== 验证码生成开始 ===");
        logger.info("手机号: {}, 生成验证码: {}", phone, code);
        
        // 先存储验证码，再发送短信，确保使用同一个验证码
        boolean stored = false;
        try {
            // 尝试使用Redis存储
            String redisKey = RedisConstant.SMS_CODE_PREFIX + phone;
            if (redisTemplate != null) {
                redisTemplate.opsForValue().set(redisKey, code, 1, TimeUnit.MINUTES);
                
                // 记录发送时间（用于频率限制）
                String sendTimeKey = RedisConstant.SMS_SEND_TIME_PREFIX + phone;
                redisTemplate.opsForValue().set(sendTimeKey, String.valueOf(System.currentTimeMillis()), 60, TimeUnit.SECONDS);
                
                stored = true;
                logger.info("验证码已存储到Redis: {}", redisKey);
            } else {
                throw new RuntimeException("Redis不可用");
            }
        } catch (Exception e) {
            logger.warn("Redis不可用，使用内存存储验证码: {}", e.getMessage());
            
            // 降级为内存存储
            long expireTime = System.currentTimeMillis() + CODE_EXPIRE_TIME;
            memoryCache.put(phone, new CodeInfo(code, expireTime));
            
            // 清理过期的内存数据
            cleanExpiredMemoryCache();
            
            stored = true;
            logger.info("验证码已存储到内存缓存");
        }

        // 只有存储成功后才发送短信
        if (stored) {
            try {
                logger.info("=== 准备发送短信验证码 ===");
                logger.info("手机号: {}, 发送验证码: {}", phone, code);
                smsService.sendSmsCode(phone, code);
                logger.info("=== 短信验证码发送成功 ===");
                logger.info("手机号: {}, 已发送验证码: {}", phone, code);
            } catch (Exception e) {
                logger.error("发送短信验证码失败: {}", e.getMessage());
                // 删除已存储的验证码
                deleteStoredCode(phone);
                throw new RuntimeException("发送短信验证码失败，请稍后重试");
            }
        } else {
            throw new RuntimeException("验证码存储失败，请稍后重试");
        }
        
        logger.info("=== 验证码生成完成 ===");
        return code;
    }

    /**
     * 验证验证码
     */
    public boolean verifyCode(String phone, String inputCode) {
        try {
            // 尝试从Redis验证
            String redisKey = RedisConstant.SMS_CODE_PREFIX + phone;
            if (redisTemplate != null) {
                String storedCode = redisTemplate.opsForValue().get(redisKey);
                
                if (storedCode != null) {
                    boolean isValid = storedCode.equals(inputCode);
                    if (isValid) {
                        // 验证成功后删除验证码
                        redisTemplate.delete(redisKey);
                        logger.info("Redis验证码验证成功，手机号: {}", phone);
                    }
                    return isValid;
                }
            }
        } catch (Exception e) {
            logger.warn("Redis验证失败，尝试内存验证: {}", e.getMessage());
        }

        // 降级为内存验证
        CodeInfo codeInfo = memoryCache.get(phone);
        if (codeInfo != null) {
            if (codeInfo.isExpired()) {
                memoryCache.remove(phone);
                logger.info("内存中的验证码已过期，手机号: {}", phone);
                return false;
            }
            
            boolean isValid = codeInfo.getCode().equals(inputCode);
            if (isValid) {
                // 验证成功后删除验证码
                memoryCache.remove(phone);
                logger.info("内存验证码验证成功，手机号: {}", phone);
            }
            return isValid;
        }

        logger.info("未找到验证码或已过期，手机号: {}", phone);
        return false;
    }

    /**
     * 检查发送频率限制
     */
    private boolean checkSendFrequency(String phone) {
        try {
            // 尝试从Redis检查
            String sendTimeKey = RedisConstant.SMS_SEND_TIME_PREFIX + phone;
            if (redisTemplate != null) {
                String lastSendTimeStr = redisTemplate.opsForValue().get(sendTimeKey);
                
                if (lastSendTimeStr != null) {
                    long lastSendTime = Long.parseLong(lastSendTimeStr);
                    long currentTime = System.currentTimeMillis();
                    return (currentTime - lastSendTime) < 60000; // 60秒内不能重复发送
                }
            }
        } catch (Exception e) {
            logger.warn("Redis频率检查失败，跳过频率限制: {}", e.getMessage());
        }
        
        return false; // Redis不可用时不限制频率
    }

    /**
     * 删除已存储的验证码
     */
    private void deleteStoredCode(String phone) {
        try {
            String redisKey = RedisConstant.SMS_CODE_PREFIX + phone;
            if (redisTemplate != null) {
                redisTemplate.delete(redisKey);
            }
        } catch (Exception e) {
            logger.warn("删除Redis验证码失败: {}", e.getMessage());
        }
        
        // 同时删除内存中的验证码
        memoryCache.remove(phone);
    }

    /**
     * 清理过期的内存缓存
     */
    private void cleanExpiredMemoryCache() {
        memoryCache.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
} 