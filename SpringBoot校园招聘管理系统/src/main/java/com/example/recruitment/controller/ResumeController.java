package com.example.recruitment.controller;

import com.example.recruitment.dto.Result;
import com.example.recruitment.entity.Resume;
import com.example.recruitment.entity.User;
import com.example.recruitment.service.ResumeService;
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
 * 简历管理控制器
 * 提供简历的CRUD操作接口
 *
 * @author system
 */
@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 获取当前用户的简历
     *
     * @return 简历对象
     */
    @GetMapping
    public Result<Resume> getMyResume() {
        try {
            Long studentId = getCurrentUserId();
            validateStudentRole(studentId);

            Resume resume = resumeService.getResumeByStudentId(studentId);
            if (resume == null) {
                return Result.error(404, "简历不存在，请先创建简历");
            }
            return Result.success(resume);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存或更新简历
     *
     * @param resume 简历对象
     * @return 保存后的简历对象
     */
    @PostMapping
    public Result<Resume> saveResume(@RequestBody Resume resume) {
        try {
            Long studentId = getCurrentUserId();
            validateStudentRole(studentId);

            Resume savedResume = resumeService.saveOrUpdateResume(resume, studentId);
            return Result.success("保存成功", savedResume);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新简历
     *
     * @param resume 简历对象
     * @return 更新后的简历对象
     */
    @PutMapping
    public Result<Resume> updateResume(@RequestBody Resume resume) {
        try {
            Long studentId = getCurrentUserId();
            validateStudentRole(studentId);

            Resume savedResume = resumeService.saveOrUpdateResume(resume, studentId);
            return Result.success("更新成功", savedResume);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 上传简历附件
     *
     * @param file 文件
     * @return 文件URL
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> uploadResume(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 保存文件（使用绝对路径，避免找不到路径）
            String baseDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "resumes" + File.separator;
            File dir = new File(baseDir);
            if (!dir.exists() && !dir.mkdirs()) {
                throw new IOException("创建目录失败：" + baseDir);
            }

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            File destFile = new File(baseDir + fileName);
            file.transferTo(destFile);

            Map<String, String> result = new HashMap<>();
            // 返回完整的URL路径，前端可以直接使用
            String fileUrl = "/uploads/resumes/" + fileName;
            result.put("url", fileUrl);
            result.put("fileName", fileName);

            return Result.success("上传成功", result);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 从JWT Token中获取当前用户ID
     */
    private Long getCurrentUserId() {
        String token = UserContext.getToken();
        if (token == null) {
            throw new RuntimeException("未找到认证信息");
        }

        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("Token无效或已过期");
        }

        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        return user.getId();
    }

    /**
     * 验证当前用户是否为学生角色
     */
    private void validateStudentRole(Long userId) {
        String token = UserContext.getToken();
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);
        if (user == null || user.getRole() != User.Role.student) {
            throw new RuntimeException("只有学生用户才能执行此操作");
        }
    }
}



