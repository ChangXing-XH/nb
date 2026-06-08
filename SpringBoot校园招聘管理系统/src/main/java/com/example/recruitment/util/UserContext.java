package com.example.recruitment.util;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户上下文工具类
 * 用于从HTTP请求头中获取JWT Token
 * 
 * @author system
 */
public class UserContext {
    
    /** HTTP请求头中Token的字段名 */
    private static final String TOKEN_HEADER = "Authorization";
    
    /** Token的前缀，格式：Bearer {token} */
    private static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 从当前HTTP请求头中获取JWT Token
     * 
     * @return JWT Token字符串，如果不存在则返回null
     */
    public static String getToken() {
        // 获取当前请求的上下文属性
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        
        // 获取HTTP请求对象
        HttpServletRequest request = attributes.getRequest();
        
        // 从请求头中获取Authorization字段的值
        String authHeader = request.getHeader(TOKEN_HEADER);
        
        // 如果存在Authorization头且以"Bearer "开头，则提取Token
        if (authHeader != null && authHeader.startsWith(TOKEN_PREFIX)) {
            // 去掉"Bearer "前缀，返回纯Token字符串
            return authHeader.substring(TOKEN_PREFIX.length());
        }
        
        return null;
    }
}

