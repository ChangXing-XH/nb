package com.example.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.recruitment.entity.Application;
import com.example.recruitment.entity.Job;
import com.example.recruitment.entity.Resume;
import com.example.recruitment.entity.User;
import com.example.recruitment.mapper.ApplicationMapper;
import com.example.recruitment.mapper.JobMapper;
import com.example.recruitment.mapper.ResumeMapper;
import com.example.recruitment.mapper.UserMapper;
import com.example.recruitment.service.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 投递记录服务实现类
 * 实现投递记录相关的业务逻辑
 * 
 * @author system
 */
@Service
public class ApplicationServiceImpl implements ApplicationService {

    @Autowired
    private ApplicationMapper applicationMapper;

    @Autowired
    private JobMapper jobMapper;

    @Autowired
    private ResumeMapper resumeMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public Application applyJob(Long jobId, Long studentId, Long resumeId) {
        // 检查是否已经投递过
        QueryWrapper<Application> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);
        queryWrapper.eq("job_id", jobId);
        Application existing = applicationMapper.selectOne(queryWrapper);
        if (existing != null) {
            throw new RuntimeException("您已经投递过该岗位");
        }

        // 检查岗位是否存在
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            throw new RuntimeException("岗位不存在");
        }

        // 检查岗位状态
        if (job.getStatus() == null || job.getStatus() != 1) {
            throw new RuntimeException("该岗位已下架");
        }

        // 创建投递记录
        Application application = new Application();
        application.setStudentId(studentId);
        application.setJobId(jobId);
        application.setResumeId(resumeId);
        application.setStatus("pending");
        application.setApplyTime(LocalDateTime.now());

        applicationMapper.insert(application);
        return application;
    }

    @Override
    public IPage<Application> getApplicationsByStudentId(Long studentId, Page<Application> page) {
        QueryWrapper<Application> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);
        queryWrapper.orderByDesc("apply_time");
        IPage<Application> result = applicationMapper.selectPage(page, queryWrapper);
        enrichPage(result);
        return result;
    }

    @Override
    public IPage<Application> getApplicationsByJobId(Long jobId, Page<Application> page) {
        QueryWrapper<Application> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("job_id", jobId);
        queryWrapper.orderByDesc("apply_time");
        IPage<Application> result = applicationMapper.selectPage(page, queryWrapper);
        enrichPage(result);
        return result;
    }

    @Override
    public IPage<Application> getApplicationsByCompanyId(Long companyId, Page<Application> page) {
        // 先查询该公司所有的岗位ID
        QueryWrapper<Job> jobQuery = new QueryWrapper<>();
        jobQuery.eq("company_id", companyId);
        jobQuery.select("id");
        List<Job> jobs = jobMapper.selectList(jobQuery);

        if (jobs.isEmpty()) {
            return new Page<>(page.getCurrent(), page.getSize(), 0);
        }

        // 查询这些岗位的投递记录
        List<Long> jobIds = jobs.stream().map(Job::getId).collect(Collectors.toList());
        QueryWrapper<Application> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("job_id", jobIds);
        queryWrapper.orderByDesc("apply_time");
        IPage<Application> result = applicationMapper.selectPage(page, queryWrapper);
        enrichPage(result);
        return result;
    }

    @Override
    public Map<String, Long> getCompanyApplicationSummary(Long companyId) {
        Map<String, Long> summary = new HashMap<>();
        summary.put("pendingCount", 0L);
        summary.put("recentPendingCount", 0L);

        QueryWrapper<Job> jobQuery = new QueryWrapper<>();
        jobQuery.eq("company_id", companyId);
        jobQuery.select("id");
        List<Job> jobs = jobMapper.selectList(jobQuery);
        if (jobs.isEmpty()) {
            return summary;
        }

        List<Long> jobIds = jobs.stream().map(Job::getId).collect(Collectors.toList());

        QueryWrapper<Application> pendingQuery = new QueryWrapper<>();
        pendingQuery.in("job_id", jobIds).eq("status", "pending");
        summary.put("pendingCount", applicationMapper.selectCount(pendingQuery));

        QueryWrapper<Application> recentQuery = new QueryWrapper<>();
        recentQuery.in("job_id", jobIds)
                .eq("status", "pending")
                .ge("apply_time", LocalDateTime.now().minusDays(7));
        summary.put("recentPendingCount", applicationMapper.selectCount(recentQuery));
        return summary;
    }

    @Override
    public boolean updateApplicationStatus(Long applicationId, String status, String remark) {
        Application application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new RuntimeException("投递记录不存在");
        }

        application.setStatus(status);
        application.setRemark(remark);
        application.setReviewTime(LocalDateTime.now());

        return applicationMapper.updateById(application) > 0;
    }

    private void enrichPage(IPage<Application> page) {
        if (page == null || page.getRecords() == null || page.getRecords().isEmpty()) {
            return;
        }
        List<Application> records = page.getRecords();

        List<Long> jobIds = records.stream()
                .map(Application::getJobId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        List<Long> resumeIds = records.stream()
                .map(Application::getResumeId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        List<Long> studentIds = records.stream()
                .map(Application::getStudentId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, Job> jobMap = Collections.emptyMap();
        if (!jobIds.isEmpty()) {
            jobMap = jobMapper.selectBatchIds(jobIds).stream()
                    .collect(Collectors.toMap(Job::getId, item -> item, (a, b) -> a, HashMap::new));
        }

        Map<Long, Resume> resumeMap = Collections.emptyMap();
        if (!resumeIds.isEmpty()) {
            resumeMap = resumeMapper.selectBatchIds(resumeIds).stream()
                    .collect(Collectors.toMap(Resume::getId, item -> item, (a, b) -> a, HashMap::new));
        }

        Map<Long, User> studentMap = Collections.emptyMap();
        if (!studentIds.isEmpty()) {
            studentMap = userMapper.selectBatchIds(studentIds).stream()
                    .collect(Collectors.toMap(User::getId, item -> item, (a, b) -> a, HashMap::new));
        }

        for (Application record : records) {
            if (record.getJobId() != null) {
                record.setJob(jobMap.get(record.getJobId()));
            }
            if (record.getResumeId() != null) {
                record.setResume(resumeMap.get(record.getResumeId()));
            }
            if (record.getStudentId() != null) {
                record.setStudent(studentMap.get(record.getStudentId()));
            }
        }
    }
}

