package com.example.recruitment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.recruitment.dto.Result;
import com.example.recruitment.entity.Application;
import com.example.recruitment.entity.User;
import com.example.recruitment.service.ApplicationService;
import com.example.recruitment.service.UserService;
import com.example.recruitment.util.JwtUtil;
import com.example.recruitment.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 投递记录管理控制器
 * 提供投递记录的CRUD操作接口
 * 
 * @author system
 */
@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 投递岗位
     * 
     * @param request 投递请求
     * @return 投递结果
     */
    @PostMapping
    public Result<Application> applyJob(@RequestBody ApplyRequest request) {
        try {
            Long studentId = getCurrentUserId();
            validateStudentRole(studentId);
            
            Application application = applicationService.applyJob(
                request.getJobId(), 
                studentId, 
                request.getResumeId()
            );
            return Result.success("投递成功", application);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取我的投递列表
     * 
     * @param page 页码
     * @param pageSize 每页数量
     * @param status 状态筛选
     * @return 投递列表
     */
    @GetMapping("/my")
    public Result<IPage<Application>> getMyApplications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {
        try {
            Long studentId = getCurrentUserId();
            validateStudentRole(studentId);
            
            Page<Application> pageObj = new Page<>(page, pageSize);
            IPage<Application> result = applicationService.getApplicationsByStudentId(studentId, pageObj);
            if (status != null && !status.trim().isEmpty()) {
                result.setRecords(
                        result.getRecords().stream()
                                .filter(item -> status.equals(item.getStatus()))
                                .toList()
                );
            }
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取公司收到的简历列表
     * 
     * @param page 页码
     * @param pageSize 每页数量
     * @return 投递列表
     */
    /**
     * 企业首页统计：待处理简历数、近7天新投递（待处理）
     */
    @GetMapping("/company-summary")
    public Result<Map<String, Long>> getCompanySummary() {
        try {
            Long companyId = getCurrentUserId();
            validateCompanyRole(companyId);
            return Result.success(applicationService.getCompanyApplicationSummary(companyId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/received")
    public Result<IPage<Application>> getReceivedResumes(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) String status) {
        try {
            Long companyId = getCurrentUserId();
            validateCompanyRole(companyId);
            
            Page<Application> pageObj = new Page<>(page, pageSize);
            IPage<Application> result = applicationService.getApplicationsByCompanyId(companyId, pageObj);

            if (jobId != null) {
                result.setRecords(
                        result.getRecords().stream()
                                .filter(item -> jobId.equals(item.getJobId()))
                                .toList()
                );
            }

            if (status != null && !status.trim().isEmpty()) {
                // 支持 "approved,interviewed" 这种逗号分隔
                String[] arr = status.split(",");
                java.util.Set<String> allowed = java.util.Arrays.stream(arr)
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(java.util.stream.Collectors.toSet());
                result.setRecords(
                        result.getRecords().stream()
                                .filter(item -> item.getStatus() != null && allowed.contains(item.getStatus()))
                                .toList()
                );
            }
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新投递状态（公司审核）
     * 
     * @param id 投递记录ID
     * @param request 更新请求
     * @return 更新结果
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateApplicationStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusRequest request) {
        try {
            Long companyId = getCurrentUserId();
            validateCompanyRole(companyId);
            
            boolean success = applicationService.updateApplicationStatus(
                id, 
                request.getStatus(), 
                request.getRemark()
            );
            if (success) {
                return Result.success("状态更新成功", null);
            } else {
                return Result.error("状态更新失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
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

    /**
     * 验证当前用户是否为公司角色
     */
    private void validateCompanyRole(Long userId) {
        String token = UserContext.getToken();
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);
        if (user == null || user.getRole() != User.Role.company) {
            throw new RuntimeException("只有公司用户才能执行此操作");
        }
    }

    /**
     * 投递请求DTO（内部类）
     */
    public static class ApplyRequest {
        private Long jobId;
        private Long resumeId;

        public Long getJobId() {
            return jobId;
        }

        public void setJobId(Long jobId) {
            this.jobId = jobId;
        }

        public Long getResumeId() {
            return resumeId;
        }

        public void setResumeId(Long resumeId) {
            this.resumeId = resumeId;
        }
    }

    /**
     * 更新状态请求DTO（内部类）
     */
    public static class UpdateStatusRequest {
        private String status;
        private String remark;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }
    }
}









