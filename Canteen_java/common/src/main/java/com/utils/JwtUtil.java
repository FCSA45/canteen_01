package com.utils;


import com.exception.StudentException;
import com.result.ResultCodeEnum;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.util.Date;

public class JwtUtil {
    // 使用HMAC-SHA256算法的密钥
    private static final SecretKey tokenSignKey = Keys.hmacShaKeyFor("M0PKKI6pYGVWWfDZw90a0lTpGYX1d4AQ".getBytes());

    public static String createToken(Long userId, String username) {
        return Jwts.builder()
                // 设置过期时间（当前时间 + 7天）
                .setExpiration(new Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000))
                // 设置主题（用于标识 token 类型）
                .setSubject("LOGIN_USER")
                // 添加自定义 claims（用户ID和用户名）
                .claim("userId", userId)
                .claim("username", username)
                // 使用 HS256 算法和密钥签名
                .signWith(tokenSignKey, SignatureAlgorithm.HS256)
                // 生成最终的 JWT
                .compact();
    }

    // 添加token解析方法 - 增强版本，包含详细日志和异常处理
    public static Long getUserId(String token) {
        System.out.println("=== JwtUtil.getUserId 开始解析 ===");
        System.out.println("输入token: " + (token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null"));
        
        try {
            if (token == null || token.trim().isEmpty()) {
                System.out.println("ERROR: Token为空或null");
                return null;
            }
            
            System.out.println("开始构建JWT解析器...");
            JwtParser parser = Jwts.parserBuilder()
                    .setSigningKey(tokenSignKey)
                    .build();
            System.out.println("JWT解析器构建完成");
            
            System.out.println("开始解析token...");
            Claims claims = parser.parseClaimsJws(token).getBody();
            System.out.println("Token解析成功，获取claims");
            
            Object userIdObj = claims.get("userId");
            System.out.println("从claims中获取userId: " + userIdObj + " (类型: " + (userIdObj != null ? userIdObj.getClass().getName() : "null") + ")");
            
            if (userIdObj == null) {
                System.out.println("ERROR: claims中没有userId字段");
                return null;
            }
            
            Long userId = null;
            if (userIdObj instanceof Long) {
                userId = (Long) userIdObj;
            } else if (userIdObj instanceof Integer) {
                userId = ((Integer) userIdObj).longValue();
            } else if (userIdObj instanceof String) {
                try {
                    userId = Long.parseLong((String) userIdObj);
                } catch (NumberFormatException e) {
                    System.out.println("ERROR: userId字符串无法转换为Long: " + userIdObj);
                    return null;
                }
            } else {
                System.out.println("ERROR: userId类型不支持: " + userIdObj.getClass().getName());
                return null;
            }
            
            System.out.println("=== JwtUtil.getUserId 解析成功，返回userId: " + userId + " ===");
            return userId;
            
        } catch (ExpiredJwtException e) {
            System.out.println("ERROR: Token已过期 - " + e.getMessage());
            e.printStackTrace();
            return null;
        } catch (UnsupportedJwtException e) {
            System.out.println("ERROR: 不支持的JWT格式 - " + e.getMessage());
            e.printStackTrace();
            return null;
        } catch (MalformedJwtException e) {
            System.out.println("ERROR: JWT格式错误 - " + e.getMessage());
            e.printStackTrace();
            return null;
        } catch (SignatureException e) {
            System.out.println("ERROR: JWT签名验证失败 - " + e.getMessage());
            e.printStackTrace();
            return null;
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: JWT参数错误 - " + e.getMessage());
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            System.out.println("ERROR: JWT解析未知异常 - " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // 添加token验证方法
    public static Claims parseToken(String token){

        if (token==null){
            throw new StudentException(ResultCodeEnum.STUDENT_LOGIN_AUTH);
        }

        try{
            JwtParser jwtParser = Jwts.parserBuilder().setSigningKey(tokenSignKey).build();
            return jwtParser.parseClaimsJws(token).getBody();
        }catch (ExpiredJwtException e){
            throw new StudentException(ResultCodeEnum.TOKEN_EXPIRED);
        }catch (JwtException e){
            throw new StudentException(ResultCodeEnum.TOKEN_INVALID);
        }
    }

    public static void main(String[] args) {
        System.out.println(createToken(8L, "18376048053"));
    }


}