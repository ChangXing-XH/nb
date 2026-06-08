package com.example.recruitment.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT工具类 - 安全增强版
 * 提供JWT Token的生成、验证和解析功能
 *
 * @author system
 */
@Component
public class JwtUtil {

    /** 从配置文件获取密钥，增强安全性 */
    @Value("${jwt.secret:CampusRecruitment2024!DefaultSecret}")
    private String secret;

    /** Token过期时间，单位：毫秒（24小时） */
    @Value("${jwt.expiration:86400000}")
    private long expiration;

    /** 缓存解析器实例，提高性能 */
    private JwtParser jwtParser;

    /**
     * 获取安全密钥
     * 将字符串密钥转换为符合安全要求的SecretKey
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * 获取JWT解析器，使用缓存提高性能
     */
    private JwtParser getJwtParser() {
        if (jwtParser == null) {
            jwtParser = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build();
        }
        return jwtParser;
    }

    /**
     * 生成JWT Token
     *
     * @param username 用户名
     * @param role     用户角色
     * @return JWT Token字符串
     */
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)  // 设置用户名为主题
                .claim("role", role)   // 添加角色信息
                .setIssuedAt(new Date())  // 设置签发时间
                .setExpiration(new Date(System.currentTimeMillis() + expiration))  // 设置过期时间
                .signWith(getSigningKey())  // 使用新的签名方法
                .compact();  // 生成最终的Token字符串
    }

    /**
     * 验证Token是否有效
     *
     * @param token JWT Token
     * @return true-有效，false-无效或已过期
     */
    public boolean validateToken(String token) {
        try {
            // 使用新的API解析Token
            getJwtParser().parseClaimsJws(token);
            return true;
        } catch (io.jsonwebtoken.security.SecurityException | io.jsonwebtoken.MalformedJwtException e) {
            // JWT格式错误
            System.out.println("Invalid JWT token: " + e.getMessage());
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            // JWT过期
            System.out.println("Expired JWT token: " + e.getMessage());
        } catch (io.jsonwebtoken.UnsupportedJwtException e) {
            // 不支持的JWT
            System.out.println("Unsupported JWT token: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            // JWT为空
            System.out.println("JWT claims string is empty: " + e.getMessage());
        }
        return false;
    }

    /**
     * 从Token中获取用户名
     *
     * @param token JWT Token
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        // 主题（Subject）即为用户名
        return claims.getSubject();
    }

    /**
     * 从Token中获取用户角色
     *
     * @param token JWT Token
     * @return 用户角色
     */
    public String getRoleFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        // 获取角色信息
        return (String) claims.get("role");
    }

    /**
     * 从Token中解析Claims
     *
     * @param token JWT Token
     * @return Claims对象
     */
    private Claims getClaimsFromToken(String token) {
        Jws<Claims> claimsJws = getJwtParser()
                .parseClaimsJws(token);
        return claimsJws.getBody();
    }
}
