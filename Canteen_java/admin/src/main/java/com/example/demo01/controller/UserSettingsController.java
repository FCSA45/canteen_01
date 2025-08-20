package com.example.demo01.controller;

import com.entity.user.AdminUsers;
import com.example.demo01.service.AdminUsersService;
import com.example.demo01.util.JwtUtil;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户设置控制器
 */
@Tag(name = "用户设置", description = "个人信息管理相关接口")
@RestController
@RequestMapping("/admin/user-settings")
public class UserSettingsController {

    @Autowired
    private AdminUsersService adminUsersService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取个人信息", description = "获取当前登录用户的个人信息")
    @GetMapping("/profile")
    public Result<AdminUsers> getProfile(HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            if (token == null || token.trim().isEmpty()) {
                return Result.error("未提供认证token");
            }

            // 从token中获取用户ID
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的认证token");
            }

            // 获取用户信息
            AdminUsers user = adminUsersService.getById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 添加调试日志
            System.out.println("🔍 [DEBUG] 用户ID: " + userId);
            System.out.println("🔍 [DEBUG] 用户名: " + user.getUsername());
            System.out.println("🔍 [DEBUG] 真实姓名: " + user.getRealName());
            System.out.println("🔍 [DEBUG] 昵称: " + user.getNickname());

            // 清除敏感信息
            user.setPassword(null);
            
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("获取个人信息失败: " + e.getMessage());
        }
    }

    /**
     * 更新个人信息
     */
    @Operation(summary = "更新个人信息", description = "更新当前用户的基本信息")
    @PutMapping("/profile")
    public Result<String> updateProfile(@Valid @RequestBody Map<String, Object> profileData, 
                                      HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            if (token == null || token.trim().isEmpty()) {
                return Result.error("未提供认证token");
            }

            // 从token中获取用户ID
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的认证token");
            }

            // 调用服务更新个人信息
            boolean success = adminUsersService.updateProfile(userId, profileData);
            if (success) {
                return Result.success("个人信息更新成功");
            } else {
                return Result.error("个人信息更新失败");
            }
        } catch (Exception e) {
            return Result.error("更新个人信息失败: " + e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @Operation(summary = "修改密码", description = "修改当前用户的登录密码")
    @PutMapping("/change-password")
    public Result<String> changePassword(@Valid @RequestBody Map<String, String> passwordData, 
                                       HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            if (token == null || token.trim().isEmpty()) {
                return Result.error("未提供认证token");
            }

            // 从token中获取用户ID
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的认证token");
            }

            String currentPassword = passwordData.get("currentPassword");
            String newPassword = passwordData.get("newPassword");
            String confirmPassword = passwordData.get("confirmPassword");

            // 参数验证
            if (currentPassword == null || currentPassword.trim().isEmpty()) {
                return Result.error("当前密码不能为空");
            }
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return Result.error("新密码不能为空");
            }
            if (confirmPassword == null || !newPassword.equals(confirmPassword)) {
                return Result.error("两次输入的新密码不一致");
            }
            if (newPassword.length() < 6) {
                return Result.error("新密码长度不能少于6位");
            }

            // 调用服务修改密码
            boolean success = adminUsersService.changePassword(userId, currentPassword, newPassword);
            if (success) {
                return Result.success("密码修改成功");
            } else {
                return Result.error("密码修改失败，请检查当前密码是否正确");
            }
        } catch (Exception e) {
            return Result.error("修改密码失败: " + e.getMessage());
        }
    }

    /**
     * 更新头像
     */
    @Operation(summary = "更新头像", description = "更新当前用户的头像URL")
    @PutMapping("/avatar")
    public Result<String> updateAvatar(@RequestBody Map<String, String> avatarData,
                                     HttpServletRequest request) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            if (token == null || token.trim().isEmpty()) {
                return Result.error("未提供认证token");
            }

            // 从token中获取用户ID
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("无效的认证token");
            }

            String avatarUrl = avatarData.get("avatarUrl");
            if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
                return Result.error("头像URL不能为空");
            }

            // 调用服务更新头像
            boolean success = adminUsersService.updateAvatar(userId, avatarUrl);
            if (success) {
                return Result.success("头像更新成功");
            } else {
                return Result.error("头像更新失败");
            }
        } catch (Exception e) {
            return Result.error("更新头像失败: " + e.getMessage());
        }
    }
} 