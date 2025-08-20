package com.example.demo01.service.impl;


import com.entity.user.AdminUsers;
import com.entity.user.CampusUsers;
import com.example.demo01.dto.LoginDto;
import com.example.demo01.exception.LeaseException;
import com.example.demo01.service.LoginService;
import com.example.demo01.service.SmsService;
import com.example.demo01.service.UsersService;
import com.example.demo01.util.JwtUtil;
import com.example.demo01.util.VerifyCodeUtil;
import com.result.RedisConstant;
import com.result.ResultCodeEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

/**
 * 登录服务实现类
 */
@Service
public class LoginServiceImpl implements LoginService {

    private static final Logger logger = LoggerFactory.getLogger(LoginServiceImpl.class);

    @Autowired
    private SmsService smsService;

    @Autowired
    private UsersService usersService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public void getSMSCode(String phone) {
        // 1. 检查手机号码是否为空
        if (!StringUtils.hasText(phone)) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_PHONE_EMPTY);
        }

        // 2. 检查Redis中是否已经存在该手机号码的key
        String key = RedisConstant.APP_LOGIN_PREFIX + phone;
        Boolean hasKey = redisTemplate.hasKey(key);
        if (hasKey != null && hasKey) {
            // 若存在，则检查其存在的时间
            Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            if (expire != null && RedisConstant.APP_LOGIN_CODE_TTL_SEC - expire < RedisConstant.APP_LOGIN_CODE_RESEND_TIME_SEC) {
                // 若存在时间不足一分钟，响应发送过于频繁
                throw new LeaseException(ResultCodeEnum.APP_SEND_SMS_TOO_OFTEN);
            }
        }

        // 3. 发送短信，并将验证码存入Redis
        String verifyCode = VerifyCodeUtil.getSixDigitCode();
        smsService.sendCode(phone, verifyCode);
        redisTemplate.opsForValue().set(key, verifyCode, RedisConstant.APP_LOGIN_CODE_TTL_SEC, TimeUnit.SECONDS);
        
        logger.info("短信验证码已发送到手机号: {}, 验证码: {}", phone, verifyCode);
    }

    @Override
    public String login(LoginDto loginDto) {
        // 1. 判断手机号码和验证码是否为空
        if (!StringUtils.hasText(loginDto.getPhone())) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_PHONE_EMPTY);
        }

        if (!StringUtils.hasText(loginDto.getCode())) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EMPTY);
        }

        // 2. 校验验证码
        String key = RedisConstant.APP_LOGIN_PREFIX + loginDto.getPhone();
        String code = redisTemplate.opsForValue().get(key);
        if (code == null) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EXPIRED);
        }

        if (!code.equals(loginDto.getCode())) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_ERROR);
        }

        // 3. 判断用户是否存在，不存在则注册（创建用户）
        CampusUsers userInfo = usersService.findByPhone(loginDto.getPhone());
        if (userInfo == null) {
            userInfo = new CampusUsers();
            userInfo.setPhone(loginDto.getPhone());
            userInfo.setStatus(1); // 1表示启用状态
            userInfo.setNickname("用户-" + loginDto.getPhone().substring(6));
            usersService.register(userInfo);
        }

        // 4. 判断用户是否被禁用
        if (userInfo.getStatus() != null && userInfo.getStatus() == 0) {
            throw new LeaseException(ResultCodeEnum.APP_ACCOUNT_DISABLED_ERROR);
        }

        // 5. 创建并返回TOKEN
        String token = jwtUtil.generateToken(userInfo.getId());
        
        // 6. 清除验证码
        redisTemplate.delete(key);
        
        logger.info("用户登录成功，手机号: {}, 用户ID: {}", loginDto.getPhone(), userInfo.getId());
        
        return token;
    }
} 