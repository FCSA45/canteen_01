package com.example.demo01.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 用户上下文工具类，用于获取当前登录用户信息
 * 增强版 - 支持多种获取方式
 */
@Slf4j
public class UserContext {
    
    private static final ThreadLocal<Long> currentUserId = new ThreadLocal<>();
    private static final ThreadLocal<String> currentUserName = new ThreadLocal<>();
    
    /**
     * 设置当前用户ID
     * 
     * @param userId 用户ID
     */
    public static void setCurrentUserId(Long userId) {
        currentUserId.set(userId);
    }
    
    /**
     * 设置当前用户名
     * 
     * @param userName 用户名
     */
    public static void setCurrentUserName(String userName) {
        currentUserName.set(userName);
    }
    
    /**
     * 设置当前用户信息
     * 
     * @param userId 用户ID
     * @param userName 用户名
     */
    public static void setCurrentUser(Long userId, String userName) {
        setCurrentUserId(userId);
        setCurrentUserName(userName);
    }
    
    /**
     * 获取当前用户ID
     * 优先从ThreadLocal获取，如果不存在则从HTTP请求中获取
     * 
     * @return 当前用户ID，如果未设置则返回默认值1L
     */
    public static Long getCurrentUserId() {
        // 1. 优先从ThreadLocal获取
        Long userId = currentUserId.get();
        if (userId != null) {
            return userId;
        }
        
        // 2. 从HTTP请求中获取
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                
                // 从请求属性中获取（拦截器设置的）
                Object userIdObj = request.getAttribute("userId");
                if (userIdObj != null) {
                    if (userIdObj instanceof Number) {
                        userId = ((Number) userIdObj).longValue();
                    } else if (userIdObj instanceof String) {
                        try {
                            userId = Long.parseLong((String) userIdObj);
                        } catch (NumberFormatException e) {
                            log.warn("用户ID格式错误: {}", userIdObj);
                        }
                    }
                }
                
                // 从请求头中获取用户ID
                if (userId == null) {
                    String userIdHeader = request.getHeader("User-Id");
                    if (userIdHeader != null && !userIdHeader.isEmpty()) {
                        try {
                            userId = Long.parseLong(userIdHeader);
                        } catch (NumberFormatException e) {
                            log.warn("请求头中用户ID格式错误: {}", userIdHeader);
                        }
                    }
                }
                
                // 从Session中获取
                if (userId == null && request.getSession(false) != null) {
                    Object sessionUserId = request.getSession(false).getAttribute("userId");
                    if (sessionUserId instanceof Number) {
                        userId = ((Number) sessionUserId).longValue();
                    }
                }
            }
        } catch (Exception e) {
            log.error("从HTTP请求获取用户ID时发生错误", e);
        }
        
        // 3. 如果还是没有获取到，使用默认值
        if (userId == null) {
            log.debug("未找到当前登录用户信息，使用默认用户ID: 1");
            userId = 1L;
        }
        
        return userId;
    }
    
    /**
     * 获取当前用户名
     * 优先从ThreadLocal获取，如果不存在则从HTTP请求中获取
     * 
     * @return 当前用户名，如果未设置则返回"system"
     */
    public static String getCurrentUserName() {
        // 1. 优先从ThreadLocal获取
        String userName = currentUserName.get();
        if (userName != null && !userName.isEmpty()) {
            return userName;
        }
        
        // 2. 从HTTP请求中获取
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                
                // 从请求属性中获取用户名
                Object userNameObj = request.getAttribute("userName");
                if (userNameObj instanceof String) {
                    userName = (String) userNameObj;
                }
                
                // 从请求头中获取用户名
                if (userName == null || userName.isEmpty()) {
                    String userNameHeader = request.getHeader("User-Name");
                    if (userNameHeader != null && !userNameHeader.isEmpty()) {
                        userName = userNameHeader;
                    }
                }
                
                // 从Session中获取
                if ((userName == null || userName.isEmpty()) && request.getSession(false) != null) {
                    Object sessionUserName = request.getSession(false).getAttribute("userName");
                    if (sessionUserName instanceof String) {
                        userName = (String) sessionUserName;
                    }
                }
            }
        } catch (Exception e) {
            log.error("从HTTP请求获取用户名时发生错误", e);
        }
        
        // 3. 如果还是没有获取到，使用默认值
        if (userName == null || userName.isEmpty()) {
            log.debug("未找到当前登录用户名，使用默认用户名: admin");
            userName = "admin";
        }
        
        return userName;
    }
    
    /**
     * 检查是否有当前登录用户
     * 
     * @return true表示有登录用户，false表示没有
     */
    public static boolean hasCurrentUser() {
        // 检查ThreadLocal
        if (currentUserId.get() != null) {
            return true;
        }
        
        // 检查HTTP请求
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                
                return request.getAttribute("userId") != null ||
                       request.getHeader("User-Id") != null ||
                       (request.getSession(false) != null && 
                        request.getSession(false).getAttribute("userId") != null);
            }
        } catch (Exception e) {
            log.error("检查登录用户时发生错误", e);
        }
        
        return false;
    }
    
    /**
     * 清除当前用户信息
     */
    public static void clear() {
        currentUserId.remove();
        currentUserName.remove();
    }
} 