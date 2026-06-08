package com.example.recruitment.controller;

import com.example.recruitment.dto.Result;
import com.example.recruitment.entity.Application;
import com.example.recruitment.entity.Job;
import com.example.recruitment.entity.Resume;
import com.example.recruitment.entity.User;
import com.example.recruitment.mapper.ApplicationMapper;
import com.example.recruitment.mapper.JobMapper;
import com.example.recruitment.mapper.ResumeMapper;
import com.example.recruitment.mapper.UserMapper;
import com.example.recruitment.service.UserService;
import com.example.recruitment.util.JwtUtil;
import com.example.recruitment.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据统计控制器
 * 提供系统统计数据接口
 * 
 * @author system
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JobMapper jobMapper;

    @Autowired
    private ApplicationMapper applicationMapper;

    @Autowired
    private ResumeMapper resumeMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 获取统计数据（仅管理员可访问）
     * 
     * @return 统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        try {
            // 验证管理员权限
            validateAdminRole();

            Map<String, Object> stats = new HashMap<>();
            
            // 统计学生数量
            long studentCount = userMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>()
                    .eq("role", "student")
            );
            stats.put("studentCount", studentCount);

            // 统计公司数量
            long companyCount = userMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>()
                    .eq("role", "company")
            );
            stats.put("companyCount", companyCount);

            // 统计岗位数量
            long jobCount = jobMapper.selectCount(null);
            stats.put("jobCount", jobCount);

            // 统计投递数量
            long applicationCount = applicationMapper.selectCount(null);
            stats.put("applicationCount", applicationCount);

            Map<String, Object> data = new HashMap<>();
            data.put("stats", stats);
            data.put("dailyApplications", buildDailyApplications());
            data.put("industryDistribution", buildIndustryDistribution());
            data.put("collegeEmploymentRates", buildCollegeEmploymentRates());

            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private List<Map<String, Object>> buildDailyApplications() {
        List<Application> allApplications = applicationMapper.selectList(null);
        Map<LocalDate, Long> countByDate = allApplications.stream()
                .filter(item -> item.getApplyTime() != null)
                .collect(Collectors.groupingBy(item -> item.getApplyTime().toLocalDate(), Collectors.counting()));

        LocalDate today = LocalDate.now();
        Map<LocalDate, Long> ordered = new LinkedHashMap<>();
        for (int i = 29; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            ordered.put(date, countByDate.getOrDefault(date, 0L));
        }

        return ordered.entrySet().stream().map(entry -> {
            Map<String, Object> item = new HashMap<>();
            item.put("date", entry.getKey().getMonthValue() + "/" + entry.getKey().getDayOfMonth());
            item.put("count", entry.getValue());
            return item;
        }).collect(Collectors.toList());
    }

    private List<Map<String, Object>> buildIndustryDistribution() {
        List<Job> jobs = jobMapper.selectList(null);
        Map<String, Long> grouped = jobs.stream()
                .collect(Collectors.groupingBy(
                        item -> (item.getWorkType() == null || item.getWorkType().trim().isEmpty()) ? "未分类" : item.getWorkType(),
                        Collectors.counting()
                ));
        return grouped.entrySet().stream().map(entry -> {
            Map<String, Object> item = new HashMap<>();
            item.put("industry", entry.getKey());
            item.put("count", entry.getValue());
            return item;
        }).collect(Collectors.toList());
    }

    private List<Map<String, Object>> buildCollegeEmploymentRates() {
        List<Resume> resumes = resumeMapper.selectList(null);
        if (resumes.isEmpty()) {
            return List.of();
        }
        Map<Long, Resume> resumeById = resumes.stream()
                .collect(Collectors.toMap(Resume::getId, item -> item, (a, b) -> a));

        List<Application> applications = applicationMapper.selectList(null);
        Map<String, Long> totalBySchool = new HashMap<>();
        Map<String, Long> successBySchool = new HashMap<>();

        for (Application application : applications) {
            if (application.getResumeId() == null) {
                continue;
            }
            Resume resume = resumeById.get(application.getResumeId());
            if (resume == null) {
                continue;
            }
            String school = (resume.getSchool() == null || resume.getSchool().trim().isEmpty()) ? "未填写学校" : resume.getSchool().trim();
            totalBySchool.put(school, totalBySchool.getOrDefault(school, 0L) + 1);
            String status = application.getStatus();
            if ("approved".equals(status) || "interviewed".equals(status) || "offered".equals(status)) {
                successBySchool.put(school, successBySchool.getOrDefault(school, 0L) + 1);
            }
        }

        return totalBySchool.entrySet().stream().map(entry -> {
            String school = entry.getKey();
            long total = entry.getValue();
            long success = successBySchool.getOrDefault(school, 0L);
            long rate = total == 0 ? 0 : Math.round((success * 100.0) / total);
            Map<String, Object> item = new HashMap<>();
            item.put("college", school);
            item.put("rate", rate);
            return item;
        }).collect(Collectors.toList());
    }

    /**
     * 验证当前用户是否为管理员角色
     */
    private void validateAdminRole() {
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
    }
}









