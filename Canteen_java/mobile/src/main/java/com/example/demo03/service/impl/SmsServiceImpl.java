package com.example.demo03.service.impl;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.example.demo03.service.SmsService;
import com.result.ResultCodeEnum;
import com.sms.AliyunSMSProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 短信服务实现类
 */
@Slf4j
@Service
public class SmsServiceImpl implements SmsService {
    
    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;
    
    @Autowired(required = false)
    private Client client;

    @Autowired(required = false)
    private AliyunSMSProperties aliyunSMSProperties;
    
    // 内存存储备选方案
    private static final Map<String, CodeInfo> memoryCache = new ConcurrentHashMap<>();
    private static final long CODE_EXPIRE_TIME = 5 * 60 * 1000; // 5分钟过期时间（毫秒）
    
    private static final String LOGIN_CODE_PREFIX = "sms:login:";
    private static final String RESET_CODE_PREFIX = "sms:reset:";
    private static final int CODE_EXPIRE_MINUTES = 5; // 验证码5分钟过期
    private static final int CODE_LENGTH = 6; // 验证码长度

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

    @Override
    public boolean sendLoginCode(String phone) {
        return sendCodeInternal(phone, "login");
    }

    @Override
    public boolean sendResetCode(String phone) {
        return sendCodeInternal(phone, "reset");
    }

    @Override
    public boolean verifyCode(String phone, String code, String type) {
        String key = getRedisKey(phone, type);
        
        try {
            // 尝试从Redis验证
            if (stringRedisTemplate != null) {
                String storedCode = stringRedisTemplate.opsForValue().get(key);
                if (storedCode != null) {
                    boolean isValid = storedCode.equals(code);
                    if (isValid) {
                        log.info("Redis验证码验证成功, phone: {}, type: {}", phone, type);
                    } else {
                        log.warn("Redis验证码验证失败, phone: {}, type: {}, input: {}, expected: {}", 
                                phone, type, code, storedCode);
                    }
                    return isValid;
                }
            }
        } catch (Exception e) {
            log.warn("Redis验证失败，尝试内存验证: {}", e.getMessage());
        }
        
        // 降级为内存验证
        CodeInfo codeInfo = memoryCache.get(key);
        if (codeInfo != null) {
            if (codeInfo.isExpired()) {
                memoryCache.remove(key);
                log.info("内存中的验证码已过期, phone: {}, type: {}", phone, type);
                return false;
            }
            
            boolean isValid = codeInfo.getCode().equals(code);
            if (isValid) {
                // 验证成功后删除验证码
                memoryCache.remove(key);
                log.info("内存验证码验证成功, phone: {}, type: {}", phone, type);
            }
            return isValid;
        }
        
        log.warn("验证码不存在或已过期, phone: {}, type: {}", phone, type);
        return false;
    }

    @Override
    public void clearCode(String phone, String type) {
        String key = getRedisKey(phone, type);
        
        try {
            // 尝试从Redis删除
            if (stringRedisTemplate != null) {
                stringRedisTemplate.delete(key);
                log.info("从Redis清除验证码, phone: {}, type: {}", phone, type);
            }
        } catch (Exception e) {
            log.warn("Redis清除失败，尝试内存清除: {}", e.getMessage());
        }
        
        // 同时从内存中删除
        memoryCache.remove(key);
        log.info("从内存清除验证码, phone: {}, type: {}", phone, type);
    }
    
    @Override
    public ResultCodeEnum sendCode(String phone, String type) {
        // 1. 检查发送频率限制（防止频繁发送）
        if (hasValidCode(phone, type)) {
            return ResultCodeEnum.APP_SEND_SMS_TOO_OFTEN;
        }

        // 2. 生成验证码
        String code = generateCode();
        
        // 3. 存储验证码到Redis/内存
        String key = getRedisKey(phone, type);
        
        try {
            // 尝试使用Redis存储
            if (stringRedisTemplate != null) {
                stringRedisTemplate.opsForValue().set(key, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
                log.info("验证码已存储到Redis: {}", key);
            } else {
                throw new RuntimeException("Redis不可用");
            }
        } catch (Exception e) {
            log.warn("Redis存储失败，使用内存存储: {}", e.getMessage());
            
            // 降级为内存存储
            long expireTime = System.currentTimeMillis() + CODE_EXPIRE_TIME;
            memoryCache.put(key, new CodeInfo(code, expireTime));
            
            // 清理过期的内存数据
            cleanExpiredMemoryCache();
            
            log.info("验证码已存储到内存缓存");
        }
        
        // 在控制台打印验证码（便于开发测试）
        System.out.println("=== 短信验证码 ===");
        System.out.println("手机号: " + phone);
        System.out.println("类型: " + type);
        System.out.println("验证码: " + code);
        System.out.println("================");

        // 4. 如果没有配置阿里云SMS，直接返回成功（开发环境）
        if (client == null || aliyunSMSProperties == null) {
            log.info("阿里云SMS未配置，使用开发模式，验证码已在控制台显示");
            return ResultCodeEnum.SUCCESS;
        }

        // 5. 构建短信请求
        SendSmsRequest request = new SendSmsRequest();
        request.setPhoneNumbers(phone);
        
        // 6. 根据类型设置短信模板
        if (Objects.equals(type, "login")) {
            request.setSignName(aliyunSMSProperties.getSignName());
            request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
        } else if (type.equals("register")) {
            request.setSignName(aliyunSMSProperties.getSignName());
            request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
        } else if (type.equals("forgot") || type.equals("reset")) {
            request.setSignName(aliyunSMSProperties.getSignName());
            request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
        } else if (type.equals("bind")) {
            // 绑定手机号验证码
            request.setSignName(aliyunSMSProperties.getSignName());
            request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
        } else if (type.equals("change-password")) {
            // 修改密码验证码
            request.setSignName(aliyunSMSProperties.getSignName());
            request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
            request.setTemplateParam("{\"code\":\"" + code + "\"}");
        } else {
            return ResultCodeEnum.PARAM_ERROR;
        }

        // 7. 发送短信
        try {
            client.sendSms(request);
            return ResultCodeEnum.SUCCESS;
        } catch (Exception e) {
            // 发送失败时，清除已生成的验证码，避免验证码泄露
            removeCode(phone, type);
            // 记录错误日志
            log.error("短信发送失败: {}", e.getMessage());
            return ResultCodeEnum.APP_SEND_SMS_ERROR;
        }
    }
    
    @Override
    public void sendSmsCode(String phone, String code) {
        // 在控制台打印验证码（便于开发测试）
        System.out.println("=== 短信验证码 ===");
        System.out.println("手机号: " + phone);
        System.out.println("验证码: " + code);
        System.out.println("================");
        
        // 如果没有配置阿里云SMS，直接返回（开发环境）
        if (client == null || aliyunSMSProperties == null) {
            log.info("阿里云SMS未配置，使用开发模式，验证码已在控制台显示");
            return;
        }
        
        // 构建短信请求
        SendSmsRequest request = new SendSmsRequest();
        request.setPhoneNumbers(phone);
        request.setSignName(aliyunSMSProperties.getSignName());
        request.setTemplateCode(aliyunSMSProperties.getTemplateCode());
        request.setTemplateParam("{\"code\":\"" + code + "\"}");
        
        // 发送短信
        try {
            client.sendSms(request);
            log.info("短信发送成功: phone={}, code={}", phone, code);
        } catch (Exception e) {
            log.error("短信发送失败: phone={}, code={}, error={}", phone, code, e.getMessage());
        }
    }
    
    /**
     * 清理过期的内存缓存
     */
    private void cleanExpiredMemoryCache() {
        memoryCache.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
    
    /**
     * 检查是否有有效的验证码
     */
    private boolean hasValidCode(String phone, String type) {
        String key = getRedisKey(phone, type);
        
        try {
            // 先检查Redis
            if (stringRedisTemplate != null) {
                String storedCode = stringRedisTemplate.opsForValue().get(key);
                if (storedCode != null) {
                    return true;
                }
            }
        } catch (Exception e) {
            log.warn("Redis检查失败，检查内存: {}", e.getMessage());
        }
        
        // 检查内存
        CodeInfo codeInfo = memoryCache.get(key);
        if (codeInfo != null && !codeInfo.isExpired()) {
            return true;
        }
        
        // 清理过期的内存数据
        if (codeInfo != null && codeInfo.isExpired()) {
            memoryCache.remove(key);
        }
        
        return false;
    }
    
    /**
     * 删除验证码
     */
    private void removeCode(String phone, String type) {
        String key = getRedisKey(phone, type);
        
        try {
            // 从Redis删除
            if (stringRedisTemplate != null) {
                stringRedisTemplate.delete(key);
            }
        } catch (Exception e) {
            log.warn("Redis删除失败: {}", e.getMessage());
        }
        
        // 从内存删除
        memoryCache.remove(key);
    }

    /**
     * 发送验证码（内部方法）
     */
    private boolean sendCodeInternal(String phone, String type) {
        try {
            // 生成6位随机验证码
            String code = generateCode();
            
            // 存储到Redis，5分钟过期
            String key = getRedisKey(phone, type);
            
            try {
                // 尝试使用Redis存储
                if (stringRedisTemplate != null) {
                    stringRedisTemplate.opsForValue().set(key, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
                    log.info("验证码已存储到Redis: {}", key);
                } else {
                    throw new RuntimeException("Redis不可用");
                }
            } catch (Exception e) {
                log.warn("Redis存储失败，使用内存存储: {}", e.getMessage());
                
                // 降级为内存存储
                long expireTime = System.currentTimeMillis() + CODE_EXPIRE_TIME;
                memoryCache.put(key, new CodeInfo(code, expireTime));
                
                // 清理过期的内存数据
                cleanExpiredMemoryCache();
                
                log.info("验证码已存储到内存缓存");
            }
            
            // 调用发送短信方法
            sendSmsCode(phone, code);
            
            return true;
        } catch (Exception e) {
            log.error("发送验证码失败", e);
            return false;
        }
    }

    /**
     * 生成验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    /**
     * 获取Redis键
     */
    private String getRedisKey(String phone, String type) {
        return switch (type) {
            case "login" -> LOGIN_CODE_PREFIX + phone;
            case "reset" -> RESET_CODE_PREFIX + phone;
            default -> "sms:" + type + ":" + phone;
        };
    }
} 