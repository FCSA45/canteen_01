package com.example.demo02.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.entity.user.CampusUsers;
import com.example.demo02.dto.BindEmailDto;
import com.example.demo02.dto.BindPhoneDto;
import com.example.demo02.dto.ChangePasswordDto;
import com.example.demo02.dto.EmailCodeLoginDto;
import com.example.demo02.dto.LoginDto;
import com.example.demo02.mapper.LoginMapper;
import com.example.demo02.service.EmailCodeService;
import com.example.demo02.service.LoginService;
import com.example.demo02.utils.VerificationCodeManager;
import com.exception.StudentException;
import com.result.ResultCodeEnum;
import com.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private LoginMapper loginMapper;
    
    @Autowired
    private EmailCodeService emailCodeService;
    
    @Autowired
    private VerificationCodeManager verificationCodeManager;


    /**
     * 学生账号密码登录
     * @param loginDto
     * @return
     */
    @Override
    public String login(LoginDto loginDto) {
        LambdaQueryWrapper<CampusUsers> loginVoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        loginVoLambdaQueryWrapper.eq(CampusUsers::getStudentId, loginDto.getStudentId());

        CampusUsers usersInfo = loginMapper.selectOne(loginVoLambdaQueryWrapper);
        //账号不存在
        if(usersInfo == null){
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_NOT_EXIST_ERROR);
        }
        //账号被禁用
        if(usersInfo.getStatus() == 0){
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_DISABLED_ERROR);
        }

        //用户名或者密码错误 - 使用BCrypt验证密码
        if(!passwordEncoder.matches(loginDto.getPassword(), usersInfo.getPassword())){
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_PASSWORD_ERROR);
        }

        // 更新登录次数和最后登录时间
        usersInfo.setLoginCount(usersInfo.getLoginCount() != null ? usersInfo.getLoginCount() + 1 : 1);
        usersInfo.setLastLoginAt(new java.util.Date());
        // 这里可以获取客户端IP地址，暂时使用默认值
        usersInfo.setLastLoginIp("127.0.0.1");
        usersInfo.setUpdatedAt(new java.util.Date());
        loginMapper.updateById(usersInfo);

        return JwtUtil.createToken(usersInfo.getId(),usersInfo.getUsername());





    }




    /**
     * 邮箱验证码登录
     */
    @Override
    public String emailCodeLogin(EmailCodeLoginDto emailCodeLoginDto) {
        // 参数校验
        if (!StringUtils.hasText(emailCodeLoginDto.getEmail()) || !StringUtils.hasText(emailCodeLoginDto.getCode())) {
            throw new StudentException(ResultCodeEnum.PARAM_ERROR);
        }

        // 验证邮箱验证码
        if (!emailCodeService.verifyEmailCode(emailCodeLoginDto.getEmail(), emailCodeLoginDto.getCode())) {
            throw new StudentException(ResultCodeEnum.APP_LOGIN_CODE_ERROR);
        }

        // 根据邮箱查询用户
        LambdaQueryWrapper<CampusUsers> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CampusUsers::getEmail, emailCodeLoginDto.getEmail());

        CampusUsers usersInfo = loginMapper.selectOne(queryWrapper);
        
        // 账号不存在
        if (usersInfo == null) {
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_NOT_EXIST_ERROR);
        }
        
        // 账号被禁用
        if (usersInfo.getStatus() == 0) {
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_DISABLED_ERROR);
        }

        // 更新登录信息
        updateLoginInfo(usersInfo);

        return JwtUtil.createToken(usersInfo.getId(), usersInfo.getUsername());
    }

    /**
     * 短信验证码登录
     */
    @Override
    public String smsLogin(String phone, String code) {
        // 参数校验
        if (!StringUtils.hasText(phone) || !StringUtils.hasText(code)) {
            throw new StudentException(ResultCodeEnum.PARAM_ERROR);
        }

        // 验证短信验证码
        if (!verificationCodeManager.verifyCode(phone, "login", code)) {
            throw new StudentException(ResultCodeEnum.APP_LOGIN_CODE_ERROR);
        }

        // 根据手机号查询用户
        LambdaQueryWrapper<CampusUsers> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CampusUsers::getPhone, phone);

        CampusUsers usersInfo = loginMapper.selectOne(queryWrapper);
        
        // 账号不存在
        if (usersInfo == null) {
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_NOT_EXIST_ERROR);
        }
        
        // 账号被禁用
        if (usersInfo.getStatus() == 0) {
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_DISABLED_ERROR);
        }

        // 清除已使用的验证码
        verificationCodeManager.removeCode(phone, "login");

        // 更新登录信息
        updateLoginInfo(usersInfo);

        return JwtUtil.createToken(usersInfo.getId(), usersInfo.getUsername());
    }

    /**
     * 绑定邮箱
     */
    @Override
    public boolean bindEmail(BindEmailDto bindEmailDto, String token) {
        // 解析token获取用户ID
        Long userId = JwtUtil.getUserId(token);
        Integer studentId = userId != null ? userId.intValue() : null;
        
        if (studentId == null) {
            throw new StudentException(ResultCodeEnum.UNAUTHORIZED);
        }
        
        // 参数校验
        if (!StringUtils.hasText(bindEmailDto.getEmail()) || !StringUtils.hasText(bindEmailDto.getCode())) {
            throw new StudentException(ResultCodeEnum.PARAM_ERROR);
        }

        // 验证邮箱验证码
        if (!emailCodeService.verifyEmailCode(bindEmailDto.getEmail(), bindEmailDto.getCode())) {
            throw new StudentException(ResultCodeEnum.APP_LOGIN_CODE_ERROR);
        }

        // 检查邮箱是否已被其他用户绑定
        LambdaQueryWrapper<CampusUsers> emailQueryWrapper = new LambdaQueryWrapper<>();
        emailQueryWrapper.eq(CampusUsers::getEmail, bindEmailDto.getEmail());
        emailQueryWrapper.ne(CampusUsers::getId, studentId);
        
        CampusUsers existingUser = loginMapper.selectOne(emailQueryWrapper);
        if (existingUser != null) {
            throw new StudentException(ResultCodeEnum.APP_REGISTER_USERNAME_EXIST);
        }

        // 根据用户ID查询当前用户
        CampusUsers currentUser = loginMapper.selectById(studentId);
        if (currentUser == null) {
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_NOT_EXIST_ERROR);
        }

        // 更新用户邮箱
        currentUser.setEmail(bindEmailDto.getEmail());
        currentUser.setUpdatedAt(new java.util.Date());
        
        int result = loginMapper.updateById(currentUser);
        return result > 0;
    }

    /**
     * 绑定手机号
     */
    @Override
    public boolean bindPhone(BindPhoneDto bindPhoneDto, String token) {
        // 解析token获取用户ID
        Long userId = JwtUtil.getUserId(token);
        Integer studentId = userId != null ? userId.intValue() : null;
        
        if (studentId == null) {
            throw new StudentException(ResultCodeEnum.UNAUTHORIZED);
        }
        
        // 参数校验
        if (!StringUtils.hasText(bindPhoneDto.getPhone()) || !StringUtils.hasText(bindPhoneDto.getCode())) {
            throw new StudentException(ResultCodeEnum.PARAM_ERROR);
        }

        // 验证手机验证码
        if (!verificationCodeManager.verifyCode(bindPhoneDto.getPhone(), "bind", bindPhoneDto.getCode())) {
            throw new StudentException(ResultCodeEnum.APP_LOGIN_CODE_ERROR);
        }

        // 检查手机号是否已被其他用户绑定
        LambdaQueryWrapper<CampusUsers> phoneQueryWrapper = new LambdaQueryWrapper<>();
        phoneQueryWrapper.eq(CampusUsers::getPhone, bindPhoneDto.getPhone());
        phoneQueryWrapper.ne(CampusUsers::getId, studentId);
        
        CampusUsers existingUser = loginMapper.selectOne(phoneQueryWrapper);
        if (existingUser != null) {
            throw new StudentException(ResultCodeEnum.APP_REGISTER_PHONE_EXIST);
        }

        // 根据用户ID查询当前用户
        CampusUsers currentUser = loginMapper.selectById(studentId);
        if (currentUser == null) {
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_NOT_EXIST_ERROR);
        }

        // 更新用户手机号
        currentUser.setPhone(bindPhoneDto.getPhone());
        currentUser.setUpdatedAt(new java.util.Date());
        
        int result = loginMapper.updateById(currentUser);
        return result > 0;
    }

    /**
     * 获取当前用户信息
     */
    @Override
    public Object getCurrentUserInfo(String token) {
        // 解析token获取用户ID
        Long userId = JwtUtil.getUserId(token);
        Integer studentId = userId != null ? userId.intValue() : null;
        if (studentId == null) {
            throw new StudentException(ResultCodeEnum.UNAUTHORIZED);
        }
        
        // 查询用户信息
        CampusUsers userInfo = loginMapper.selectById(studentId);
        if (userInfo == null) {
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_NOT_EXIST_ERROR);
        }
        
        return userInfo;
    }

    /**
     * 发送邮箱验证码
     */
    @Override
    public boolean sendEmailVerificationCode(String email) {
        // 参数校验
        if (!StringUtils.hasText(email)) {
            throw new StudentException(ResultCodeEnum.PARAM_ERROR);
        }
        
        // 委托给邮箱验证码服务
        return emailCodeService.sendEmailCode(email);
    }

    /**
     * 更新用户登录信息
     */
    private void updateLoginInfo(CampusUsers usersInfo) {
        usersInfo.setLoginCount(usersInfo.getLoginCount() != null ? usersInfo.getLoginCount() + 1 : 1);
        usersInfo.setLastLoginAt(new java.util.Date());
        usersInfo.setLastLoginIp("127.0.0.1");
        usersInfo.setUpdatedAt(new java.util.Date());
        loginMapper.updateById(usersInfo);
    }

    /**
     * 修改密码
     */
    @Override
    public boolean changePassword(ChangePasswordDto changePasswordDto, String token) {
        // 解析token获取用户ID
        Long userId = JwtUtil.getUserId(token);
        Integer studentId = userId != null ? userId.intValue() : null;
        
        if (studentId == null) {
            throw new StudentException(ResultCodeEnum.UNAUTHORIZED);
        }
        
        // 参数校验
        if (!StringUtils.hasText(changePasswordDto.getPhone()) || 
            !StringUtils.hasText(changePasswordDto.getCode()) ||
            !StringUtils.hasText(changePasswordDto.getNewPassword())) {
            throw new StudentException(ResultCodeEnum.PARAM_ERROR);
        }

        // 根据用户ID查询当前用户
        CampusUsers currentUser = loginMapper.selectById(studentId);
        if (currentUser == null) {
            throw new StudentException(ResultCodeEnum.APP_ACCOUNT_NOT_EXIST_ERROR);
        }

        // 验证用户绑定的手机号是否匹配
        if (!changePasswordDto.getPhone().equals(currentUser.getPhone())) {
            throw new StudentException(ResultCodeEnum.PARAM_ERROR.getCode(), "手机号与当前账号绑定的手机号不匹配");
        }

        // 验证手机验证码
        if (!verificationCodeManager.verifyCode(changePasswordDto.getPhone(), "change-password", changePasswordDto.getCode())) {
            throw new StudentException(ResultCodeEnum.APP_LOGIN_CODE_ERROR);
        }

        // 加密新密码
        String encodedPassword = passwordEncoder.encode(changePasswordDto.getNewPassword());
        
        // 更新用户密码
        currentUser.setPassword(encodedPassword);
        currentUser.setUpdatedAt(new java.util.Date());
        
        int result = loginMapper.updateById(currentUser);
        return result > 0;
    }
}
