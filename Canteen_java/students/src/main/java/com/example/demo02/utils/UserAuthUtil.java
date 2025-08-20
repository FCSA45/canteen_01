package com.example.demo02.utils;

import com.utils.JwtUtil;
import com.exception.StudentException;
import com.result.ResultCodeEnum;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

/**
 * 用户认证工具类
 * 用于从HTTP请求头中解析JWT Token并获取当前登录用户信息
 */
public class UserAuthUtil {
    
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    
    /**
     * 获取当前请求的HttpServletRequest对象
     * @return HttpServletRequest对象
     */
    private static HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new StudentException(ResultCodeEnum.STUDENT_LOGIN_AUTH);
        }
        return attributes.getRequest();
    }
    
    /**
     * 从当前HTTP请求头中获取JWT Token
     * @return JWT Token字符串，如果没有找到则抛出异常
     */
    public static String getTokenFromRequest() {
        HttpServletRequest request = getCurrentRequest();
        String authHeader = request.getHeader(AUTHORIZATION_HEADER);
        
        if (!StringUtils.hasText(authHeader)) {
            throw new StudentException(ResultCodeEnum.STUDENT_LOGIN_AUTH);
        }
        
        if (!authHeader.startsWith(BEARER_PREFIX)) {
            throw new StudentException(ResultCodeEnum.STUDENT_LOGIN_AUTH);
        }
        
        return authHeader.substring(BEARER_PREFIX.length());
    }
    
    /**
     * 获取当前登录用户的ID
     * @return 用户ID
     * @throws StudentException 如果Token无效或用户未登录
     */
    public static Long getCurrentUserId() {
        try {
            String token = getTokenFromRequest();
            return JwtUtil.getUserId(token);
        } catch (Exception e) {
            throw new StudentException(ResultCodeEnum.STUDENT_LOGIN_AUTH);
        }
    }
    
    /**
     * 验证当前用户是否已登录
     * @return 如果已登录返回true，否则抛出异常
     */
    public static boolean isUserLoggedIn() {
        try {
            getCurrentUserId();
            return true;
        } catch (StudentException e) {
            throw e;
        }
    }
    
    /**
     * 获取当前用户ID，如果未登录则返回null而不抛出异常
     * @return 用户ID或null
     */
    public static Long getCurrentUserIdSafely() {
        try {
            return getCurrentUserId();
        } catch (Exception e) {
            return null;
        }
    }
} 