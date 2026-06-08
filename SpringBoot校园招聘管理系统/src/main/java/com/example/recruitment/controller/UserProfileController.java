package com.example.recruitment.controller;

import com.example.recruitment.dto.Result;
import com.example.recruitment.entity.User;
import com.example.recruitment.service.UserService;
import com.example.recruitment.util.JwtUtil;
import com.example.recruitment.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户资料相关接口（头像等）
 */
@RestController
@RequestMapping("/api/user")
public class UserProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 更新个人资料（所有已登录用户）
     */
    @PutMapping("/profile")
    public Result<Map<String, Object>> updateProfile(@RequestBody UpdateProfileRequest request) {
        try {
            if (request == null) {
                return Result.error("请求参数不能为空");
            }

            User user = userService.findByUsername(getUsernameFromToken());
            if (user == null) {
                return Result.error("用户不存在");
            }

            user.setName(trimToNull(request.getName()));
            user.setEmail(trimToNull(request.getEmail()));
            user.setPhone(trimToNull(request.getPhone()));

            boolean ok = userService.updateUser(user);
            if (!ok) {
                return Result.error("更新失败");
            }

            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("name", user.getName());
            data.put("role", user.getRole().name());
            data.put("email", user.getEmail());
            data.put("phone", user.getPhone());
            data.put("avatarUrl", user.getAvatarUrl());
            return Result.success("更新成功", data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 上传并更新头像
     */
    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            Long userId = getCurrentUserId();
            User user = userService.findByUsername(getUsernameFromToken());
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 统一使用绝对路径，确保不会出现“找不到路径”
            String baseDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "avatar" + File.separator;
            File dir = new File(baseDir);
            if (!dir.exists() && !dir.mkdirs()) {
                throw new IOException("创建目录失败：" + baseDir);
            }

            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf('.'));
            }

            String fileName = System.currentTimeMillis() + "_" + userId + ext;
            File destFile = new File(baseDir + fileName);
            file.transferTo(destFile);

            String fileUrl = "/uploads/avatar/" + fileName;
            user.setAvatarUrl(fileUrl);
            userService.updateUser(user);

            Map<String, String> data = new HashMap<>();
            data.put("avatarUrl", fileUrl);
            return Result.success("头像上传成功", data);
        } catch (IOException e) {
            return Result.error("头像上传失败：" + e.getMessage());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private Long getCurrentUserId() {
        String token = UserContext.getToken();
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new RuntimeException("未登录或Token无效");
        }
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return user.getId();
    }

    private String getUsernameFromToken() {
        String token = UserContext.getToken();
        return jwtUtil.getUsernameFromToken(token);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static class UpdateProfileRequest {
        private String name;
        private String email;
        private String phone;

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
    }
}


