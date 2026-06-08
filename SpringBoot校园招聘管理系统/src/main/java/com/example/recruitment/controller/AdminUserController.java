package com.example.recruitment.controller;

import com.example.recruitment.dto.Result;
import com.example.recruitment.entity.User;
import com.example.recruitment.service.UserService;
import com.example.recruitment.util.JwtUtil;
import com.example.recruitment.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 管理员用户管理接口
 * 仅管理员可访问
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户列表，支持角色和关键词过滤
     */
    @GetMapping
    public Result<Map<String, Object>> listUsers(@RequestParam(required = false) String role,
                                                 @RequestParam(required = false) String keyword) {
        try {
            validateAdminRole();
            List<User> users = userService.listUsers(role, keyword);
            Map<String, Object> data = new HashMap<>();
            data.put("list", users);
            data.put("total", users.size());
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建用户（管理员）
     */
    @PostMapping
    public Result<Void> createUser(@RequestBody CreateUserRequest request) {
        try {
            validateAdminRole();
            if (request == null || isBlank(request.getUsername()) || isBlank(request.getPassword()) || isBlank(request.getRole())) {
                return Result.error("用户名、密码、角色不能为空");
            }
            if (userService.findByUsername(request.getUsername()) != null) {
                return Result.error("用户名已存在");
            }
            if (!isBlank(request.getEmail()) && userService.findByEmail(request.getEmail()) != null) {
                return Result.error("邮箱已被使用");
            }

            User user = new User();
            user.setUsername(request.getUsername().trim());
            user.setPassword(request.getPassword());
            user.setName(isBlank(request.getName()) ? request.getUsername().trim() : request.getName().trim());
            user.setEmail(isBlank(request.getEmail()) ? null : request.getEmail().trim());
            user.setPhone(isBlank(request.getPhone()) ? null : request.getPhone().trim());
            user.setRole(User.Role.valueOf(request.getRole().trim().toLowerCase()));
            user.setCreateTime(LocalDateTime.now());

            boolean ok = userService.saveUser(user);
            if (ok) {
                return Result.success("创建成功", null);
            }
            return Result.error("创建失败");
        } catch (IllegalArgumentException e) {
            return Result.error("角色参数不正确");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户角色
     */
    @PutMapping("/{id}/role")
    public Result<Void> updateRole(@PathVariable Long id, @RequestParam String role) {
        try {
            validateAdminRole();
            User.Role targetRole = User.Role.valueOf(role.trim().toLowerCase());
            boolean ok = userService.updateUserRole(id, targetRole);
            if (ok) {
                return Result.success("更新成功", null);
            }
            return Result.error("更新失败");
        } catch (IllegalArgumentException e) {
            return Result.error("角色参数不正确");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除用户（不可删除自己）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        try {
            String username = validateAdminRole();
            User current = userService.findByUsername(username);
            if (current != null && current.getId() != null && current.getId().equals(id)) {
                return Result.error("不能删除当前登录管理员账号");
            }
            boolean ok = userService.deleteUser(id);
            if (ok) {
                return Result.success("删除成功", null);
            }
            return Result.error("删除失败，用户不存在");
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return Result.error("删除失败：该用户仍有关联的岗位/简历/投递数据，请先清理后再删除");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 验证管理员身份
     */
    private String validateAdminRole() {
        String token = UserContext.getToken();
        if (token == null) {
            throw new RuntimeException("未找到认证信息");
        }
        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("Token无效或已过期");
        }
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);
        if (user == null || user.getRole() != User.Role.admin) {
            throw new RuntimeException("只有管理员才能访问此接口");
        }
        return username;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static class CreateUserRequest {
        private String username;
        private String password;
        private String name;
        private String email;
        private String phone;
        private String role;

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

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }
}


