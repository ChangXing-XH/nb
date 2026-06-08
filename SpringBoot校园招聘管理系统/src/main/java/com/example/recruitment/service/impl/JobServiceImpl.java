package com.example.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.recruitment.entity.Job;
import com.example.recruitment.mapper.JobMapper;
import com.example.recruitment.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 岗位服务实现类
 * 实现岗位相关的业务逻辑
 * 
 * @author system
 */
@Service
public class JobServiceImpl implements JobService {

    /** 岗位数据访问层 */
    @Autowired
    private JobMapper jobMapper;

    /**
     * 获取所有活跃的岗位（状态为发布的岗位）
     * 
     * @return 岗位列表，按创建时间倒序排列
     */
    @Override
    public List<Job> getAllActiveJobs() {
        // 构建查询条件：状态为1（发布状态）
        QueryWrapper<Job> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");
        return jobMapper.selectList(queryWrapper);
    }

    /**
     * 分页查询岗位（只查询发布的岗位）
     * 
     * @param page 分页对象，包含页码和每页数量
     * @return 分页结果，包含岗位列表和分页信息
     */
    @Override
    public IPage<Job> getJobsByPage(Page<Job> page) {
        return getJobsByPage(page, null, null);
    }

    /**
     * 分页查询岗位（支持搜索）
     * 
     * @param page 分页对象，包含页码和每页数量
     * @param title 岗位名称（可选）
     * @param location 工作地点（可选）
     * @return 分页结果，包含岗位列表和分页信息
     */
    @Override
    public IPage<Job> getJobsByPage(Page<Job> page, String title, String location) {
        // 构建查询条件：状态为1（发布状态）
        QueryWrapper<Job> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        
        // 如果提供了岗位名称，进行模糊查询
        if (title != null && !title.trim().isEmpty()) {
            queryWrapper.like("title", title);
        }
        
        // 如果提供了工作地点，进行模糊查询
        if (location != null && !location.trim().isEmpty()) {
            queryWrapper.like("location", location);
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");
        // 执行分页查询
        return jobMapper.selectPage(page, queryWrapper);
    }

    /**
     * 根据ID获取岗位详情
     * 
     * @param id 岗位ID
     * @return 岗位对象，如果不存在则返回null
     */
    @Override
    public Job getJobById(Long id) {
        return jobMapper.selectById(id);
    }

    /**
     * 创建岗位
     * 权限验证：设置company_id为当前用户ID，确保只能以自己的身份创建岗位
     * 
     * @param job 岗位对象
     * @param currentUserId 当前用户ID
     * @return 创建后的岗位对象（包含生成的ID）
     */
    @Override
    public Job createJob(Job job, Long currentUserId) {
        // 设置公司ID为当前用户ID（权限控制）
        job.setCompanyId(currentUserId);
        // 默认状态为发布（1）
        job.setStatus(1);
        // 设置创建时间和更新时间
        job.setCreateTime(LocalDateTime.now());
        job.setUpdateTime(LocalDateTime.now());
        // 执行插入操作
        jobMapper.insert(job);
        return job;
    }

    /**
     * 更新岗位
     * 权限验证：只能更新自己创建的岗位
     * 
     * @param job 岗位对象（必须包含id字段）
     * @param currentUserId 当前用户ID
     * @return 更新后的岗位对象
     * @throws RuntimeException 如果岗位不存在或无权修改
     */
    @Override
    public Job updateJob(Job job, Long currentUserId, boolean isAdmin) {
        // 查询原岗位信息
        Job existingJob = jobMapper.selectById(job.getId());
        if (existingJob == null) {
            throw new RuntimeException("岗位不存在");
        }
        // 权限验证：检查岗位是否属于当前用户
        if (!isAdmin && !existingJob.getCompanyId().equals(currentUserId)) {
            throw new RuntimeException("无权修改此岗位");
        }
        
        // 更新更新时间
        job.setUpdateTime(LocalDateTime.now());
        // 执行更新操作
        jobMapper.updateById(job);
        // 返回更新后的岗位信息
        return jobMapper.selectById(job.getId());
    }

    /**
     * 删除岗位
     * 权限验证：只能删除自己创建的岗位
     * 
     * @param id 岗位ID
     * @param currentUserId 当前用户ID
     * @return true-删除成功
     * @throws RuntimeException 如果岗位不存在或无权删除
     */
    @Override
    public boolean deleteJob(Long id, Long currentUserId, boolean isAdmin) {
        // 查询岗位信息
        Job job = jobMapper.selectById(id);
        if (job == null) {
            throw new RuntimeException("岗位不存在");
        }
        // 权限验证：检查岗位是否属于当前用户
        if (!isAdmin && !job.getCompanyId().equals(currentUserId)) {
            throw new RuntimeException("无权删除此岗位");
        }
        
        // 执行删除操作
        jobMapper.deleteById(id);
        return true;
    }

    /**
     * 更新岗位状态（上架/下架）
     * 权限验证：只能修改自己创建的岗位状态
     * 
     * @param id 岗位ID
     * @param status 状态值：1-发布，0-下架
     * @param currentUserId 当前用户ID
     * @return true-更新成功
     * @throws RuntimeException 如果岗位不存在或无权修改
     */
    @Override
    public boolean updateJobStatus(Long id, Integer status, Long currentUserId, boolean isAdmin) {
        // 查询岗位信息
        Job job = jobMapper.selectById(id);
        if (job == null) {
            throw new RuntimeException("岗位不存在");
        }
        // 权限验证：检查岗位是否属于当前用户
        if (!isAdmin && !job.getCompanyId().equals(currentUserId)) {
            throw new RuntimeException("无权修改此岗位状态");
        }
        
        // 更新状态和更新时间
        job.setStatus(status);
        job.setUpdateTime(LocalDateTime.now());
        // 执行更新操作
        jobMapper.updateById(job);
        return true;
    }

    /**
     * 根据公司ID获取岗位列表
     * 
     * @param companyId 公司用户ID
     * @return 岗位列表，按创建时间倒序排列
     */
    @Override
    public List<Job> getJobsByCompanyId(Long companyId) {
        // 构建查询条件：公司ID等于指定值
        QueryWrapper<Job> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("company_id", companyId);
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");
        return jobMapper.selectList(queryWrapper);
    }
}

