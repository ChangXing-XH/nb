package com.example.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 * 用于返回用户登录后的信息
 * 
 * @author system
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    /** JWT Token，用于后续请求的身份验证 */
    private String token;
    
    /** 用户名 */
    private String username;
    
    /** 用户角色 */
    private String role;
    
    /** 用户姓名 */
    private String name;
}

