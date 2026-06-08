package com.example.recruitment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.recruitment.dto.Result;
import com.example.recruitment.entity.Job;
import com.example.recruitment.entity.User;
import com.example.recruitment.mapper.UserMapper;
import com.example.recruitment.service.JobService;
import com.example.recruitment.service.UserService;
import com.example.recruitment.util.JwtUtil;
import com.example.recruitment.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 岗位管理控制器
 * 提供岗位的CRUD操作接口
 * 
 * @author system
 */
@RestController
@RequestMapping("/api/jobs")
public class JobController {

    /** 岗位服务 */
    @Autowired
    private JobService jobService;

    /** 用户服务 */
    @Autowired
    private UserService userService;

    /** JWT工具类 */
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取所有活跃的岗位（公开接口，无需认证）
     * 支持分页和搜索
     * 
     * @param title 岗位名称（可选）
     * @param location 工作地点（可选）
     * @param page 当前页码，默认为1
     * @param pageSize 每页数量，默认为10
     * @return 返回岗位列表和分页信息
     */
    @GetMapping
    public Result<Map<String, Object>> getAllJobs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Job> pageObj = new Page<>(page, pageSize);
        IPage<Job> jobPage = jobService.getJobsByPage(pageObj, title, location);
        enrichJobs(jobPage.getRecords());
        
        // 转换为前端需要的格式
        Map<String, Object> result = new HashMap<>();
        result.put("list", jobPage.getRecords());
        result.put("total", jobPage.getTotal());
        result.put("page", jobPage.getCurrent());
        result.put("pageSize", jobPage.getSize());
        
        return Result.success(result);
    }

    /**
     * 分页查询岗位（公开接口，无需认证）
     * 
     * @param current 当前页码，默认为1
     * @param size 每页数量，默认为10
     * @return 分页结果，包含岗位列表和分页信息
     */
    @GetMapping("/page")
    public Result<IPage<Job>> getJobsByPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Job> page = new Page<>(current, size);
        IPage<Job> jobPage = jobService.getJobsByPage(page);
        return Result.success(jobPage);
    }

    /**
     * 根据ID获取岗位详情（公开接口，无需认证）
     * 
     * @param id 岗位ID
     * @return 岗位详情，如果不存在则返回错误信息
     */
    @GetMapping("/{id}")
    public Result<Job> getJob(@PathVariable Long id) {
        Job job = jobService.getJobById(id);
        if (job == null) {
            return Result.error("岗位不存在");
        }
        enrichJob(job);
        return Result.success(job);
    }

    /**
     * 创建岗位（需要公司用户权限）
     * 注意：需要配置Spring Security才能使用@PreAuthorize
     * 当前使用JWT Token验证，从请求头Authorization中获取token
     * 
     * @param job 岗位对象
     * @return 创建成功的岗位对象，如果失败则返回错误信息
     */
    @PostMapping
    // @PreAuthorize("hasRole('COMPANY')") // 需要Spring Security支持
    public Result<Job> createJob(@RequestBody Job job) {
        try {
            Long userId = getCurrentUserId();
            User currentUser = validateCompanyOrAdminRole();
            if (currentUser.getRole() == User.Role.admin && job.getCompanyId() != null) {
                userId = job.getCompanyId();
            }
            Job createdJob = jobService.createJob(job, userId);
            return Result.success("创建成功", createdJob);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新岗位（需要公司用户权限，只能更新自己创建的岗位）
     * 
     * @param id 岗位ID
     * @param job 岗位对象（包含要更新的字段）
     * @return 更新后的岗位对象，如果失败则返回错误信息
     */
    @PutMapping("/{id}")
    // @PreAuthorize("hasRole('COMPANY')") // 需要Spring Security支持
    public Result<Job> updateJob(@PathVariable Long id,
                                 @RequestBody Job job) {
        try {
            Long userId = getCurrentUserId();
            User currentUser = validateCompanyOrAdminRole();
            job.setId(id);
            Job updatedJob = jobService.updateJob(job, userId, currentUser.getRole() == User.Role.admin);
            return Result.success("更新成功", updatedJob);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除岗位（需要公司用户权限，只能删除自己创建的岗位）
     * 
     * @param id 岗位ID
     * @return 删除成功信息，如果失败则返回错误信息
     */
    @DeleteMapping("/{id}")
    // @PreAuthorize("hasRole('COMPANY')") // 需要Spring Security支持
    public Result<Void> deleteJob(@PathVariable Long id) {
        try {
            Long userId = getCurrentUserId();
            User currentUser = validateCompanyOrAdminRole();
            jobService.deleteJob(id, userId, currentUser.getRole() == User.Role.admin);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新岗位状态（上架/下架）
     * 需要公司用户权限，只能修改自己创建的岗位状态
     * 
     * @param id 岗位ID
     * @param status 状态值：1-发布，0-下架
     * @return 更新成功信息，如果失败则返回错误信息
     */
    @PatchMapping("/{id}/status")
    // @PreAuthorize("hasRole('COMPANY')") // 需要Spring Security支持
    public Result<Void> updateJobStatus(@PathVariable Long id,
                                        @RequestParam Integer status) {
        try {
            Long userId = getCurrentUserId();
            User currentUser = validateCompanyOrAdminRole();
            jobService.updateJobStatus(id, status, userId, currentUser.getRole() == User.Role.admin);
            return Result.success("状态更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户的岗位列表（需要公司用户权限）
     * 
     * @return 当前用户创建的所有岗位列表，如果失败则返回错误信息
     */
    @GetMapping("/my")
    // @PreAuthorize("hasRole('COMPANY')") // 需要Spring Security支持
    public Result<List<Job>> getMyJobs() {
        try {
            Long userId = getCurrentUserId();
            validateCompanyOrAdminRole();
            List<Job> jobs = jobService.getJobsByCompanyId(userId);
            enrichJobs(jobs);
            return Result.success(jobs);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private void enrichJobs(List<Job> jobs) {
        if (jobs == null || jobs.isEmpty()) {
            return;
        }
        Map<Long, String> companyNameMap = jobs.stream()
                .map(Job::getCompanyId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toMap(
                        id -> id,
                        id -> {
                            User company = userMapper.selectById(id);
                            if (company == null) {
                                return "-";
                            }
                            return company.getName() != null && !company.getName().trim().isEmpty()
                                    ? company.getName()
                                    : company.getUsername();
                        }
                ));
        for (Job job : jobs) {
            enrichJob(job, companyNameMap);
        }
    }

    private void enrichJob(Job job) {
        if (job == null) {
            return;
        }
        Map<Long, String> companyNameMap = new HashMap<>();
        if (job.getCompanyId() != null) {
            User company = userMapper.selectById(job.getCompanyId());
            if (company != null) {
                companyNameMap.put(
                        job.getCompanyId(),
                        company.getName() != null && !company.getName().trim().isEmpty()
                                ? company.getName()
                                : company.getUsername()
                );
            }
        }
        enrichJob(job, companyNameMap);
    }

    private void enrichJob(Job job, Map<Long, String> companyNameMap) {
        if (job == null) {
            return;
        }
        if (job.getSalaryMin() != null && job.getSalaryMax() != null) {
            job.setSalaryRange(job.getSalaryMin().stripTrailingZeros().toPlainString()
                    + "-" + job.getSalaryMax().stripTrailingZeros().toPlainString());
        } else if (job.getSalaryMin() != null) {
            job.setSalaryRange(job.getSalaryMin().stripTrailingZeros().toPlainString());
        } else if (job.getSalaryMax() != null) {
            job.setSalaryRange(job.getSalaryMax().stripTrailingZeros().toPlainString());
        } else {
            job.setSalaryRange("-");
        }
        if (job.getCompanyId() != null) {
            job.setCompanyName(companyNameMap.getOrDefault(job.getCompanyId(), "-"));
        } else {
            job.setCompanyName("-");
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
     * 验证当前用户是否为公司角色
     */
    private User validateCompanyOrAdminRole() {
        String token = UserContext.getToken();
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.findByUsername(username);
        if (user == null || (user.getRole() != User.Role.company && user.getRole() != User.Role.admin)) {
            throw new RuntimeException("只有公司或管理员用户才能执行此操作");
        }
        return user;
    }
}

