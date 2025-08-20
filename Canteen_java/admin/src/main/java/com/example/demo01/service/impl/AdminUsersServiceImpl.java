package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.user.AdminUsers;
import com.example.demo01.dto.LoginRequest;
import com.example.demo01.dto.LoginResponse;
import com.example.demo01.dto.PhoneLoginRequest;
import com.example.demo01.dto.RegisterRequest;
import com.example.demo01.dto.EmailCodeLoginDto;
import com.example.demo01.dto.EmailRegisterDto;
import com.example.demo01.mapper.AdminUsersMapper;
import com.example.demo01.service.AdminUsersService;
import com.example.demo01.service.EmailCodeService;
import com.example.demo01.util.JwtUtil;
import com.example.demo01.util.PasswordEncoder;
import com.example.demo01.util.SmsCodeUtil;
import com.result.Result;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
* @author 35112
* @description 针对表【admin_users】的数据库操作Service实现
* @createDate 2025-05-30 00:26:50
*/
@Slf4j
@Service
public class AdminUsersServiceImpl extends ServiceImpl<AdminUsersMapper, AdminUsers>
    implements AdminUsersService{

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SmsCodeUtil smsCodeUtil;

    @Autowired
    private EmailCodeService emailCodeService;

    /**
     * 根据用户名查询管理员
     *
     * @param username 用户名
     * @return 管理员对象
     */
    @Override
    public AdminUsers findByUsername(String username) {
        LambdaQueryWrapper<AdminUsers> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdminUsers::getUsername, username);
        return getOne(queryWrapper);
    }

    /**
     * 根据手机号查询管理员
     *
     * @param phone 手机号
     * @return 管理员对象
     */
    @Override
    public AdminUsers findByPhone(String phone) {
        LambdaQueryWrapper<AdminUsers> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdminUsers::getPhone, phone);
        return getOne(queryWrapper);
    }

    /**
     * 根据邮箱查询管理员
     *
     * @param email 邮箱地址
     * @return 管理员对象
     */
    @Override
    public AdminUsers findByEmail(String email) {
        LambdaQueryWrapper<AdminUsers> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AdminUsers::getEmail, email);
        return getOne(queryWrapper);
    }

    /**
     * 注册管理员
     *
     * @param user 管理员信息
     * @return 注册结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean register(AdminUsers user) {
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(1); // 1表示正常状态
        }
        // 移除nickname默认设置为username的逻辑，让用户在个人中心自己设置交流昵称
        if (user.getRole() == null) {
            user.setRole("admin"); // 默认管理员角色
        }
        user.setCreatedAt(new Date());
        user.setUpdatedAt(new Date());
        return save(user);
    }

    /**
     * 更新最后登录信息
     *
     * @param userId 用户ID

     */
    @Override
    public void updateLoginInfo(Long userId) {
        AdminUsers user = getById(userId);
        if (user != null) {
            user.setLastLoginAt(new Date());

            user.setLoginCount(user.getLoginCount() == null ? 1 : user.getLoginCount() + 1);
            updateById(user);
        }
    }

    /**
     * 管理员账号密码登录
     *
     * @param loginRequest 登录请求
     * @param clientIp     客户端IP
     * @return 登录结果
     */
    @Override
    public Result<LoginResponse> login(LoginRequest loginRequest, String clientIp) {
        // 根据用户名查询管理员
        AdminUsers user = findByUsername(loginRequest.getUsername());
        if (user == null) {
            return Result.error("管理员不存在");
        }

        // 验证密码
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }

        // 检查账号状态
        if (user.getStatus() == null || user.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }

        // 更新登录信息
        updateLoginInfo(user.getId());

        // 生成JWT令牌和用户信息
        String token = jwtUtil.generateToken(user.getId());
        LoginResponse.UserInfoDTO userInfo = buildUserInfoDTO(user);

        return Result.success(LoginResponse.builder()
                .token(token)
                .userInfo(userInfo)
                .build(), "登录成功");
    }

    /**
     * 管理员手机验证码登录
     *
     * @param phoneLoginRequest 手机登录请求

     * @return 登录结果
     */
    @Override
    public Result<LoginResponse> loginWithCode(PhoneLoginRequest phoneLoginRequest, HttpSession session) {
        // 验证验证码
        if (!smsCodeUtil.verifyCode(phoneLoginRequest.getPhone(), phoneLoginRequest.getCode(),session)){
            return Result.error("验证码错误或已过期");
        }

        // 根据手机号查询管理员
        AdminUsers user = findByPhone(phoneLoginRequest.getPhone());
        if (user == null) {
            return Result.error("管理员不存在");
        }

        // 检查账号状态
        if (user.getStatus() == null || user.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }

        // 更新登录信息
        updateLoginInfo(user.getId());

        // 生成JWT令牌和用户信息
        String token = jwtUtil.generateToken(user.getId());
        LoginResponse.UserInfoDTO userInfo = buildUserInfoDTO(user);

        return Result.success(LoginResponse.builder()
                .token(token)
                .userInfo(userInfo)
                .build(), "登录成功");
    }

    /**
     * 管理员邮箱验证码登录
     *
     * @param emailLoginRequest 邮箱登录请求
     * @param clientIp          客户端IP
     * @return 登录结果
     */
    @Override
    public Result<LoginResponse> emailLogin(EmailCodeLoginDto emailLoginRequest, String clientIp) {
        try {
            // 验证邮箱验证码
            if (!emailCodeService.verifyEmailCode(emailLoginRequest.getEmail(), emailLoginRequest.getCode())) {
                return Result.error("验证码错误或已过期");
            }
            
            // 根据邮箱查询管理员
            AdminUsers user = findByEmail(emailLoginRequest.getEmail());
            if (user == null) {
                return Result.error("邮箱未绑定管理员账号");
            }
            
            // 检查账号状态
            if (user.getStatus() == null || user.getStatus() != 1) {
                return Result.error("账号已被禁用");
            }
            
            // 清除已使用的验证码
            emailCodeService.clearEmailCode(emailLoginRequest.getEmail());
            
            // 更新登录信息
            updateLoginInfo(user.getId());
            
            // 生成JWT令牌和用户信息
            String token = jwtUtil.generateToken(user.getId());
            LoginResponse.UserInfoDTO userInfo = buildUserInfoDTO(user);
            
            return Result.success(LoginResponse.builder()
                    .token(token)
                    .userInfo(userInfo)
                    .build(), "登录成功");
            
        } catch (Exception e) {
            log.error("邮箱登录失败", e);
            return Result.error("登录失败");
        }
    }

    /**
     * 管理员注册
     *
     * @param registerRequest 注册请求
     * @return 注册结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Object> registerAdmin(RegisterRequest registerRequest,HttpSession session) {
        // 验证验证码
        if (!smsCodeUtil.verifyCode(registerRequest.getPhone(), registerRequest.getCode(),session)) {
            return Result.error("验证码错误或已过期");
        }

        // 检查用户名是否已存在
        if (findByUsername(registerRequest.getUsername()) != null) {
            return Result.error("用户名已存在");
        }

        // 检查手机号是否已存在
        if (findByPhone(registerRequest.getPhone()) != null) {
            return Result.error("手机号已注册");
        }

        // 创建管理员对象
        AdminUsers user = new AdminUsers();
        user.setUsername(registerRequest.getUsername());
        user.setRealName(registerRequest.getRealName());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setPhone(registerRequest.getPhone());
        user.setNickname(null); // 昵称默认为空，用户可在个人中心设置用于交流平台的昵称
        user.setRole("admin"); // 默认管理员角色
        user.setStatus(1); // 1表示正常状态
        user.setCreatedAt(new Date());
        user.setUpdatedAt(new Date());

        // 保存管理员
        boolean saved = register(user);
        if (!saved) {
            return Result.error("注册失败，请重试");
        }

        // 返回注册结果
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("phone", user.getPhone());
        data.put("role", user.getRole());

        return Result.success(data, "管理员注册成功");
    }

    /**
     * 管理员邮箱注册
     *
     * @param emailRegisterRequest 邮箱注册请求
     * @return 注册结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Object> emailRegister(EmailRegisterDto emailRegisterRequest) {
        try {
            // 验证邮箱验证码
            if (!emailCodeService.verifyEmailCode(emailRegisterRequest.getEmail(), emailRegisterRequest.getCode())) {
                return Result.error("验证码错误或已过期");
            }
            
            // 检查用户名是否已存在
            if (findByUsername(emailRegisterRequest.getUsername()) != null) {
                return Result.error("用户名已存在");
            }
            
            // 检查邮箱是否已存在
            if (findByEmail(emailRegisterRequest.getEmail()) != null) {
                return Result.error("邮箱已注册");
            }
            
            // 创建管理员对象
            AdminUsers user = new AdminUsers();
            user.setUsername(emailRegisterRequest.getUsername());
            user.setRealName(emailRegisterRequest.getRealName());
            user.setNickname(emailRegisterRequest.getNickname());
            user.setPassword(passwordEncoder.encode(emailRegisterRequest.getPassword()));
            user.setEmail(emailRegisterRequest.getEmail());
            user.setRole("admin"); // 默认管理员角色
            user.setStatus(1); // 1表示正常状态
            user.setCreatedAt(new Date());
            user.setUpdatedAt(new Date());
            
            // 保存管理员
            boolean saved = register(user);
            if (!saved) {
                return Result.error("注册失败，请重试");
            }
            
            // 清除已使用的验证码
            emailCodeService.clearEmailCode(emailRegisterRequest.getEmail());
            
            // 返回注册结果
            Map<String, Object> data = new HashMap<>();
            data.put("username", user.getUsername());
            data.put("email", user.getEmail());
            data.put("realName", user.getRealName());
            data.put("role", user.getRole());
            
            return Result.success(data, "管理员邮箱注册成功");
            
        } catch (Exception e) {
            log.error("邮箱注册失败", e);
            return Result.error("注册失败");
        }
    }

    /**
     * 发送短信验证码
     *
     * @param phone 手机号
     * @return 发送结果
     */
    @Override
    public Result<Void> sendSmsCode(String phone, HttpSession session) {
        try {
            // 验证手机号格式
            if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
                return Result.error("手机号格式不正确");
            }


            // 发送验证码
            String code = smsCodeUtil.generateCode(phone,session);
            if (code != null && !code.isEmpty()) {
                //将验证码存储到session
                session.setAttribute("sms-code",code);
                return Result.success();
            } else {
                return Result.error("验证码发送失败");
            }


        } catch (Exception e) {
            return Result.error("验证码发送失败：" + e.getMessage());
        }
    }

    /**
     * 发送邮箱验证码
     *
     * @param email 邮箱地址
     * @return 发送结果
     */
    @Override
    public Result<Void> sendEmailCode(String email) {
        try {
            // 验证邮箱格式
            if (email == null || !email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
                return Result.error("邮箱格式不正确");
            }
            
            // 发送邮箱验证码
            boolean sent = emailCodeService.sendEmailCode(email);
            if (sent) {
                return Result.success();
            } else {
                return Result.error("邮箱验证码发送失败");
            }
        } catch (Exception e) {
            log.error("发送邮箱验证码失败", e);
            return Result.error("发送验证码失败：" + e.getMessage());
        }
    }

    /**
     * 更新个人信息
     *
     * @param userId 用户ID
     * @param profileData 个人信息数据
     * @return 更新结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProfile(Long userId, Map<String, Object> profileData) {
        try {
            AdminUsers user = getById(userId);
            if (user == null) {
                return false;
            }

            // 更新允许修改的字段
            if (profileData.containsKey("nickname")) {
                user.setNickname((String) profileData.get("nickname"));
            }
            if (profileData.containsKey("realName")) {
                user.setRealName((String) profileData.get("realName"));
            }
            if (profileData.containsKey("phone")) {
                String phone = (String) profileData.get("phone");
                // 检查手机号是否被其他用户使用
                AdminUsers existingUser = findByPhone(phone);
                if (existingUser != null && !existingUser.getId().equals(userId)) {
                    return false; // 手机号已被其他用户使用
                }
                user.setPhone(phone);
            }
            if (profileData.containsKey("email")) {
                user.setEmail((String) profileData.get("email"));
            }

            user.setUpdatedAt(new Date());
            return updateById(user);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 修改密码
     *
     * @param userId 用户ID
     * @param currentPassword 当前密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        try {
            AdminUsers user = getById(userId);
            if (user == null) {
                return false;
            }

            // 验证当前密码
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                return false;
            }

            // 更新密码
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setUpdatedAt(new Date());
            return updateById(user);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 更新头像
     *
     * @param userId 用户ID
     * @param avatarUrl 头像URL
     * @return 更新结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAvatar(Long userId, String avatarUrl) {
        try {
            AdminUsers user = getById(userId);
            if (user == null) {
                return false;
            }

            user.setAvatar(avatarUrl);
            user.setUpdatedAt(new Date());
            return updateById(user);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 构建用户信息DTO
     *
     * @param user 管理员对象
     * @return 用户信息DTO
     */
    private LoginResponse.UserInfoDTO buildUserInfoDTO(AdminUsers user) {
        return LoginResponse.UserInfoDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .realName(user.getRealName())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .build();
    }

}




