package com.example.recruitment.controller;

import com.example.recruitment.dto.LoginRequest;
import com.example.recruitment.dto.LoginResponse;
import com.example.recruitment.dto.Result;
import com.example.recruitment.entity.User;
import com.example.recruitment.service.UserService;
import com.example.recruitment.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 处理用户登录、注册等认证相关的请求
 * 
 * @author system
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** 用户服务 */
    @Autowired
    private UserService userService;

    /** JWT工具类 */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录接口
     * 
     * @param request 登录请求对象，包含用户名和密码
     * @return 登录响应对象，包含JWT Token和用户信息，如果登录失败则返回错误信息
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        // 根据用户名查询用户
        User user = userService.findByUsername(request.getUsername());
        
        // 验证用户名和密码
        // 注意：生产环境应使用BCrypt等加密方式验证密码，而不是明文比较
        if (user == null || !user.getPassword().equals(request.getPassword())) {
            return Result.error(401, "用户名或密码错误");
        }

        // 生成JWT Token，包含用户名和角色信息
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        // 构建用户信息
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("name", user.getName());
        userInfo.put("role", user.getRole().name());
        userInfo.put("email", user.getEmail());
        userInfo.put("phone", user.getPhone());
        userInfo.put("avatarUrl", user.getAvatarUrl());

        // 构建响应数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", userInfo);

        // 返回成功响应
        return Result.success("登录成功", data);
    }

    /**
     * 用户注册接口
     * 
     * @param request 注册请求对象，包含用户名、密码、邮箱等信息
     * @return 注册结果，如果注册失败则返回错误信息
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterRequest request) {
        // 检查用户名是否已存在
        User existingUser = userService.findByUsername(request.getUsername());
        if (existingUser != null) {
            return Result.error("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            User existingEmail = userService.findByEmail(request.getEmail());
            if (existingEmail != null) {
                return Result.error("邮箱已被使用");
            }
        }

        // 创建新用户
        User newUser = new User();
        newUser.setUsername(request.getUsername());
        newUser.setPassword(request.getPassword()); // 生产环境应使用BCrypt加密
        newUser.setEmail(request.getEmail());
        newUser.setName(request.getName());
        newUser.setRole(User.Role.student); // 默认注册为学生
        newUser.setCreateTime(LocalDateTime.now());

        // 保存用户
        boolean success = userService.saveUser(newUser);
        if (success) {
            return Result.success("注册成功", null);
        } else {
            return Result.error("注册失败，请稍后重试");
        }
    }

    /**
     * 获取当前用户信息
     * 
     * @return 用户信息
     */
    @GetMapping("/user/info")
    public Result<Map<String, Object>> getUserInfo() {
        try {
            String token = com.example.recruitment.util.UserContext.getToken();
            if (token == null || !jwtUtil.validateToken(token)) {
                return Result.error(401, "未登录或Token无效");
            }

            String username = jwtUtil.getUsernameFromToken(token);
            User user = userService.findByUsername(username);
            if (user == null) {
                return Result.error(404, "用户不存在");
            }

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("name", user.getName());
            userInfo.put("role", user.getRole().name());
            userInfo.put("email", user.getEmail());
            userInfo.put("phone", user.getPhone());
            userInfo.put("avatarUrl", user.getAvatarUrl());

            return Result.success(userInfo);
        } catch (Exception e) {
            return Result.error("获取用户信息失败：" + e.getMessage());
        }
    }

    /**
     * 注册请求DTO（内部类）
     */
    public static class RegisterRequest {
        private String username;
        private String password;
        private String email;
        private String name;

        // Getters and Setters
        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}

