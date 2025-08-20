package com.example.demo02.utils;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 验证码管理器
 * 负责验证码的生成、存储、验证和清理
 */
@Component
public class VerificationCodeManager {

    /**
     * 验证码存储容器
     * Key: phone_type (例如: 13800138000_register)
     * Value: 验证码信息对象
     */
    private final Map<String, CodeInfo> codeStorage = new ConcurrentHashMap<>();

    /**
     * 验证码有效期（分钟）
     */
    private static final int CODE_EXPIRE_MINUTES = 1;

    /**
     * 验证码长度
     */
    private static final int CODE_LENGTH = 6;

    /**
     * 生成并存储验证码
     *
     * @param phone 手机号
     * @param type  验证码类型（register, login, forgot等）
     * @return 生成的验证码
     */
    public String generateCode(String phone, String type) {
        // 生成6位随机数字验证码
        String code = generateRandomCode();
        
        // 创建验证码信息对象
        CodeInfo codeInfo = new CodeInfo(code, LocalDateTime.now().plusMinutes(CODE_EXPIRE_MINUTES));
        
        // 存储验证码
        String key = buildKey(phone, type);
        codeStorage.put(key, codeInfo);
        
        // 清理过期验证码
        cleanExpiredCodes();
        
        return code;
    }

    /**
     * 验证验证码
     *
     * @param phone 手机号
     * @param type  验证码类型
     * @param code  用户输入的验证码
     * @return 验证是否成功
     */
    public boolean verifyCode(String phone, String type, String code) {
        String key = buildKey(phone, type);
        CodeInfo codeInfo = codeStorage.get(key);
        
        if (codeInfo == null) {
            return false; // 验证码不存在
        }
        
        if (LocalDateTime.now().isAfter(codeInfo.getExpireTime())) {
            // 验证码已过期，删除并返回false
            codeStorage.remove(key);
            return false;
        }
        
        if (codeInfo.getCode().equals(code)) {
            // 验证成功，删除验证码（一次性使用）
            codeStorage.remove(key);
            return true;
        }
        
        return false; // 验证码不匹配
    }

    /**
     * 检查验证码是否存在且未过期
     *
     * @param phone 手机号
     * @param type  验证码类型
     * @return 是否存在有效验证码
     */
    public boolean hasValidCode(String phone, String type) {
        String key = buildKey(phone, type);
        CodeInfo codeInfo = codeStorage.get(key);
        
        if (codeInfo == null) {
            return false;
        }
        
        if (LocalDateTime.now().isAfter(codeInfo.getExpireTime())) {
            // 过期则删除
            codeStorage.remove(key);
            return false;
        }
        
        return true;
    }

    /**
     * 删除指定的验证码
     *
     * @param phone 手机号
     * @param type  验证码类型
     * @return 是否删除成功
     */
    public boolean removeCode(String phone, String type) {
        String key = buildKey(phone, type);
        return codeStorage.remove(key) != null;
    }

    /**
     * 清理过期的验证码
     */
    public void cleanExpiredCodes() {
        LocalDateTime now = LocalDateTime.now();
        codeStorage.entrySet().removeIf(entry -> now.isAfter(entry.getValue().getExpireTime()));
    }

    /**
     * 生成随机验证码
     *
     * @return 6位数字验证码
     */
    private String generateRandomCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        
        return code.toString();
    }

    /**
     * 构建存储键
     *
     * @param phone 手机号
     * @param type  验证码类型
     * @return 存储键
     */
    private String buildKey(String phone, String type) {
        return phone + "_" + type;
    }

    /**
     * 验证码信息内部类
     */
    private static class CodeInfo {
        private final String code;
        private final LocalDateTime expireTime;

        public CodeInfo(String code, LocalDateTime expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }

        public String getCode() {
            return code;
        }

        public LocalDateTime getExpireTime() {
            return expireTime;
        }
    }
} 