package com.example.recruitment.controller;

import com.example.recruitment.dto.Result;
import com.example.recruitment.entity.JobFair;
import com.example.recruitment.entity.User;
import com.example.recruitment.service.JobFairService;
import com.example.recruitment.service.UserService;
import com.example.recruitment.util.JwtUtil;
import com.example.recruitment.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-fairs")
public class JobFairController {
    @Autowired
    private JobFairService jobFairService;
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping
    public Result<List<JobFair>> listAll() {
        return Result.success(jobFairService.listAll());
    }

    @PostMapping
    public Result<JobFair> create(@RequestBody JobFair jobFair) {
        try {
            validateAdminRole();
            return Result.success("创建成功", jobFairService.create(jobFair));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<JobFair> update(@PathVariable Long id, @RequestBody JobFair jobFair) {
        try {
            validateAdminRole();
            jobFair.setId(id);
            return Result.success("更新成功", jobFairService.update(jobFair));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            validateAdminRole();
            if (jobFairService.delete(id)) {
                return Result.success("删除成功", null);
            }
            return Result.error("删除失败，招聘会不存在");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private User validateAdminRole() {
        String token = UserContext.getToken();
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new RuntimeException("未登录或Token无效");
        }
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);
        if (user == null || user.getRole() != User.Role.admin) {
            throw new RuntimeException("只有管理员用户才能执行此操作");
        }
        return user;
    }
}
