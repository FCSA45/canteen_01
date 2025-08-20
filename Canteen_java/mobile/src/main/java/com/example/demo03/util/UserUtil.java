package com.example.demo03.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;



/**
 * 用户工具类 - 获取当前登录用户信息
 */
@Slf4j
public class UserUtil {

    /**
     * 获取当前登录用户ID
     * 优先从JWT token中获取，如果不存在则返回默认值
     * 
     * @return 用户ID
     */
    public static Long getCurrentUserId() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                
                // 优先从请求属性中获取（JWT拦截器设置的）
                Object userIdObj = request.getAttribute("userId");
                if (userIdObj != null) {
                    if (userIdObj instanceof Number) {
                        return ((Number) userIdObj).longValue();
                    }
                    if (userIdObj instanceof String) {
                        try {
                            return Long.parseLong((String) userIdObj);
                        } catch (NumberFormatException e) {
                            log.warn("用户ID格式错误: {}", userIdObj);
                        }
                    }
                }
                
                // 从请求头中获取用户ID（兼容方案）
                String userIdHeader = request.getHeader("User-Id");
                if (userIdHeader != null && !userIdHeader.isEmpty()) {
                    try {
                        return Long.parseLong(userIdHeader);
                    } catch (NumberFormatException e) {
                        log.warn("请求头中用户ID格式错误: {}", userIdHeader);
                    }
                }
                
                // 从Session中获取（如果有的话）
                Object sessionUserId = request.getSession(false) != null ? 
                    request.getSession(false).getAttribute("userId") : null;
                if (sessionUserId instanceof Number) {
                    return ((Number) sessionUserId).longValue();
                }
            }
            
            log.debug("未找到当前登录用户信息，使用默认用户ID: 1");
            return 1L; // 默认用户ID
            
        } catch (Exception e) {
            log.error("获取当前用户ID时发生错误", e);
            return 1L; // 发生异常时返回默认用户ID
        }
    }

    /**
     * 获取当前登录用户名（如果可用）
     * 
     * @return 用户名，如果不可用则返回"system"
     */
    public static String getCurrentUserName() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                
                // 从请求属性中获取用户名
                Object userNameObj = request.getAttribute("userName");
                if (userNameObj instanceof String) {
                    return (String) userNameObj;
                }
                
                // 从请求头中获取用户名
                String userNameHeader = request.getHeader("User-Name");
                if (userNameHeader != null && !userNameHeader.isEmpty()) {
                    return userNameHeader;
                }
                
                // 从Session中获取
                Object sessionUserName = request.getSession(false) != null ? 
                    request.getSession(false).getAttribute("userName") : null;
                if (sessionUserName instanceof String) {
                    return (String) sessionUserName;
                }
            }
            
            return "system"; // 默认用户名
            
        } catch (Exception e) {
            log.error("获取当前用户名时发生错误", e);
            return "system";
        }
    }

    /**
     * 检查是否有当前登录用户
     * 
     * @return true表示有登录用户，false表示没有
     */
    public static boolean hasCurrentUser() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                
                // 检查是否有用户ID信息
                return request.getAttribute("userId") != null ||
                       request.getHeader("User-Id") != null ||
                       (request.getSession(false) != null && 
                        request.getSession(false).getAttribute("userId") != null);
            }
            
            return false;
            
        } catch (Exception e) {
            log.error("检查登录用户时发生错误", e);
            return false;
        }
    }

    /**
     * 设置当前用户信息到请求属性中
     * 通常在拦截器或过滤器中调用
     * 
     * @param request 请求对象
     * @param userId 用户ID
     * @param userName 用户名
     */
    public static void setCurrentUser(HttpServletRequest request, Long userId, String userName) {
        if (request != null) {
            if (userId != null) {
                request.setAttribute("userId", userId);
            }
            if (userName != null && !userName.isEmpty()) {
                request.setAttribute("userName", userName);
            }
        }
    }
} 