package com.example.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.recruitment.entity.JobFair;
import com.example.recruitment.mapper.JobFairMapper;
import com.example.recruitment.service.JobFairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobFairServiceImpl implements JobFairService {
    @Autowired
    private JobFairMapper jobFairMapper;

    @Override
    public List<JobFair> listAll() {
        QueryWrapper<JobFair> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("fair_date").orderByDesc("create_time");
        return jobFairMapper.selectList(wrapper);
    }

    @Override
    public JobFair getById(Long id) {
        return jobFairMapper.selectById(id);
    }

    @Override
    public JobFair create(JobFair jobFair) {
        if (jobFair.getStatus() == null || jobFair.getStatus().trim().isEmpty()) {
            jobFair.setStatus("draft");
        }
        jobFair.setCreateTime(LocalDateTime.now());
        jobFair.setUpdateTime(LocalDateTime.now());
        jobFairMapper.insert(jobFair);
        return jobFair;
    }

    @Override
    public JobFair update(JobFair jobFair) {
        JobFair existing = jobFairMapper.selectById(jobFair.getId());
        if (existing == null) {
            throw new RuntimeException("招聘会不存在");
        }
        jobFair.setCreateTime(existing.getCreateTime());
        jobFair.setUpdateTime(LocalDateTime.now());
        jobFairMapper.updateById(jobFair);
        return jobFairMapper.selectById(jobFair.getId());
    }

    @Override
    public boolean delete(Long id) {
        return jobFairMapper.deleteById(id) > 0;
    }
}
