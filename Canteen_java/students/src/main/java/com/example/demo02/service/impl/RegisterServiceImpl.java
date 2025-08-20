package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.entity.user.CampusUsers;
import com.example.demo02.dto.RegisterDto;
import com.example.demo02.dto.EmailRegisterDto;
import com.example.demo02.mapper.RegisterMapper;
import com.example.demo02.service.RegisterService;
import com.example.demo02.service.EmailCodeService;
import com.example.demo02.utils.VerificationCodeManager;
import com.exception.StudentException;
import com.result.ResultCodeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@Service
public class RegisterServiceImpl implements RegisterService {

    @Autowired
    private RegisterMapper registerMapper;
    
    @Autowired
    private VerificationCodeManager verificationCodeManager;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private EmailCodeService emailCodeService;

    /**
     * 学生使用手机号注册
     * @param registerDto 注册信息
     * @return 注册结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String register(RegisterDto registerDto) {

        // 1. 检查学号是否已经注册
        LambdaQueryWrapper<CampusUsers> studentIdQuery = new LambdaQueryWrapper<>();
        studentIdQuery.eq(CampusUsers::getStudentId, registerDto.getStudentId());
        CampusUsers existingUserByStudentId = registerMapper.selectOne(studentIdQuery);

        if (existingUserByStudentId != null) {
            throw new StudentException(ResultCodeEnum.APP_REGISTER_USERNAME_EXIST);
        }

        // 2. 检查手机号是否已经注册
        LambdaQueryWrapper<CampusUsers> phoneQuery = new LambdaQueryWrapper<>();
        phoneQuery.eq(CampusUsers::getPhone, registerDto.getPhone());
        CampusUsers existingUserByPhone = registerMapper.selectOne(phoneQuery);

        if (existingUserByPhone != null) {
            throw new StudentException(ResultCodeEnum.APP_REGISTER_PHONE_EXIST);
        }

        // 3. 验证手机验证码
        boolean isCodeValid = verificationCodeManager.verifyCode(
            registerDto.getPhone(), 
            "register", 
            registerDto.getCode()
        );
        
        if (!isCodeValid) {
            throw new StudentException(ResultCodeEnum.APP_REGISTER_CODE_ERROR);
        }

        // 4. 创建新用户
        CampusUsers newUser = new CampusUsers();
        newUser.setStudentId(registerDto.getStudentId());
        newUser.setUsername(registerDto.getStudentId()); // 默认用户名为学号
        newUser.setPhone(registerDto.getPhone());
        
        // 设置真实姓名（如果提供）
        if (registerDto.getRealName() != null && !registerDto.getRealName().trim().isEmpty()) {
            newUser.setRealName(registerDto.getRealName().trim());
        }
        
        // 5. 加密密码
        String encodedPassword = passwordEncoder.encode(registerDto.getPassword());
        newUser.setPassword(encodedPassword);
        
        // 6. 设置默认值
        newUser.setBalance(BigDecimal.valueOf(500)); // 初始余额为500，与邮箱注册保持一致
        newUser.setPoints(0); // 初始积分为0
        newUser.setLevel(1); // 初始等级为1
        newUser.setExp(0); // 初始经验值为0
        newUser.setStatus(1); // 状态正常
        newUser.setIsVerified(0); // 未实名认证
        newUser.setLoginCount(0); // 登录次数为0
        newUser.setCreatedAt(new Date());
        newUser.setUpdatedAt(new Date());

        // 7. 保存用户信息
        int result = registerMapper.insert(newUser);
        
        if (result <= 0) {
            throw new StudentException(ResultCodeEnum.FAIL);
        }

        return "注册成功";
    }

    /**
     * 学生使用邮箱注册
     * @param emailRegisterDto 邮箱注册信息
     * @return 注册结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String emailRegister(EmailRegisterDto emailRegisterDto) {
        
        // 1. 检查学号是否已经注册
        LambdaQueryWrapper<CampusUsers> studentIdQuery = new LambdaQueryWrapper<>();
        studentIdQuery.eq(CampusUsers::getStudentId, emailRegisterDto.getStudentId());
        CampusUsers existingUserByStudentId = registerMapper.selectOne(studentIdQuery);

        if (existingUserByStudentId != null) {
            throw new StudentException(ResultCodeEnum.APP_REGISTER_USERNAME_EXIST);
        }

        // 2. 检查邮箱是否已经注册
        LambdaQueryWrapper<CampusUsers> emailQuery = new LambdaQueryWrapper<>();
        emailQuery.eq(CampusUsers::getEmail, emailRegisterDto.getEmail());
        CampusUsers existingUserByEmail = registerMapper.selectOne(emailQuery);

        if (existingUserByEmail != null) {
            throw new StudentException(ResultCodeEnum.APP_REGISTER_PHONE_EXIST); // 复用手机号已注册的错误码
        }

        // 3. 验证邮箱验证码
        boolean isCodeValid = emailCodeService.verifyEmailCode(
            emailRegisterDto.getEmail(), 
            emailRegisterDto.getCode()
        );
        
        if (!isCodeValid) {
            throw new StudentException(ResultCodeEnum.APP_REGISTER_CODE_ERROR);
        }

        // 4. 创建新用户
        CampusUsers newUser = new CampusUsers();
        newUser.setStudentId(emailRegisterDto.getStudentId());
        newUser.setUsername(emailRegisterDto.getStudentId()); // 默认用户名为学号
        newUser.setEmail(emailRegisterDto.getEmail());
        
        // 设置真实姓名和昵称（如果提供）
        if (emailRegisterDto.getRealName() != null && !emailRegisterDto.getRealName().trim().isEmpty()) {
            newUser.setRealName(emailRegisterDto.getRealName().trim());
        }
        if (emailRegisterDto.getNickname() != null && !emailRegisterDto.getNickname().trim().isEmpty()) {
            newUser.setNickname(emailRegisterDto.getNickname().trim());
        }
        
        // 5. 加密密码
        String encodedPassword = passwordEncoder.encode(emailRegisterDto.getPassword());
        newUser.setPassword(encodedPassword);
        
        // 6. 设置默认值
        newUser.setBalance(BigDecimal.valueOf(500)); // 初始余额为0
        newUser.setPoints(0); // 初始积分为0
        newUser.setLevel(1); // 初始等级为1
        newUser.setExp(0); // 初始经验值为0
        newUser.setStatus(1); // 状态正常
        newUser.setIsVerified(0); // 未实名认证
        newUser.setLoginCount(0); // 登录次数为0
        newUser.setCreatedAt(new Date());
        newUser.setUpdatedAt(new Date());

        // 7. 保存用户信息
        int result = registerMapper.insert(newUser);
        
        if (result <= 0) {
            throw new StudentException(ResultCodeEnum.FAIL);
        }

        // 8. 清除验证码
        emailCodeService.clearEmailCode(emailRegisterDto.getEmail());

        return "邮箱注册成功";
    }
}
