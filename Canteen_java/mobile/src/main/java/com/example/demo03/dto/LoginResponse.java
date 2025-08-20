package com.example.demo03.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    
    /**
     * JWT token
     */
    private String token;
    
    /**
     * 用户信息
     */
    private UserInfo userInfo;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserInfo {
        /**
         * 用户ID
         */
        private Long id;
        
        /**
         * 工号
         */
        private String staffId;
        
        /**
         * 用户名
         */
        private String username;
        
        /**
         * 真实姓名
         */
        private String realName;
        
        /**
         * 昵称
         */
        private String nickname;
        
        /**
         * 头像
         */
        private String avatar;
        
        /**
         * 手机号
         */
        private String phone;
        
        /**
         * 窗口ID
         */
        private Long windowId;
        
        /**
         * 餐厅ID
         */
        private Long restaurantId;
        
        /**
         * 权限角色
         */
        private String role = "window_staff";
    }
} 