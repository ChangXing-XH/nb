package com.example.recruitment.dto;

import lombok.Data;

/**
 * 登录请求DTO
 * 用于接收用户登录请求的参数
 * 
 * @author system
 */
@Data
public class LoginRequest {
    /** 用户名 */
    private String username;
    
    /** 密码 */
    private String password;
}

