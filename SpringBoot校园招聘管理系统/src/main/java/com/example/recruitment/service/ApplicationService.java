package com.example.recruitment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.recruitment.entity.Application;

import java.util.List;

/**
 * 投递记录服务接口
 * 提供投递记录相关的业务逻辑方法
 * 
 * @author system
 */
public interface ApplicationService {
    
    /**
     * 投递岗位
     * 
     * @param jobId 职位ID
     * @param studentId 学生用户ID
     * @param resumeId 简历ID
     * @return 投递记录对象
     */
    Application applyJob(Long jobId, Long studentId, Long resumeId);
    
    /**
     * 获取学生的投递列表
     * 
     * @param studentId 学生用户ID
     * @param page 分页对象
     * @return 分页结果
     */
    IPage<Application> getApplicationsByStudentId(Long studentId, Page<Application> page);
    
    /**
     * 获取岗位的投递列表（公司查看收到的简历）
     * 
     * @param jobId 职位ID
     * @param page 分页对象
     * @return 分页结果
     */
    IPage<Application> getApplicationsByJobId(Long jobId, Page<Application> page);
    
    /**
     * 获取公司所有岗位的投递列表
     * 
     * @param companyId 公司用户ID
     * @param page 分页对象
     * @return 分页结果
     */
    IPage<Application> getApplicationsByCompanyId(Long companyId, Page<Application> page);
    
    /**
     * 更新投递状态
     * 
     * @param applicationId 投递记录ID
     * @param status 新状态
     * @param remark 备注
     * @return 是否更新成功
     */
    boolean updateApplicationStatus(Long applicationId, String status, String remark);

    /**
     * 企业端首页统计：待处理数、近7天新投递（待处理）
     */
    java.util.Map<String, Long> getCompanyApplicationSummary(Long companyId);
}









