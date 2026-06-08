package com.example.recruitment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.recruitment.entity.Job;

import java.util.List;

/**
 * 岗位服务接口
 * 提供岗位相关的业务逻辑方法
 * 
 * @author system
 */
public interface JobService {
    
    /**
     * 获取所有活跃的岗位（状态为发布的岗位）
     * 
     * @return 岗位列表，按创建时间倒序排列
     */
    List<Job> getAllActiveJobs();
    
    /**
     * 分页查询岗位（只查询发布的岗位）
     * 
     * @param page 分页对象，包含页码和每页数量
     * @return 分页结果，包含岗位列表和分页信息
     */
    IPage<Job> getJobsByPage(Page<Job> page);

    /**
     * 分页查询岗位（支持搜索）
     * 
     * @param page 分页对象，包含页码和每页数量
     * @param title 岗位名称（可选）
     * @param location 工作地点（可选）
     * @return 分页结果，包含岗位列表和分页信息
     */
    IPage<Job> getJobsByPage(Page<Job> page, String title, String location);
    
    /**
     * 根据ID获取岗位详情
     * 
     * @param id 岗位ID
     * @return 岗位对象，如果不存在则返回null
     */
    Job getJobById(Long id);
    
    /**
     * 创建岗位
     * 权限验证：只有公司用户才能创建，且company_id会被设置为当前用户ID
     * 
     * @param job 岗位对象
     * @param currentUserId 当前用户ID
     * @return 创建后的岗位对象（包含生成的ID）
     */
    Job createJob(Job job, Long currentUserId);
    
    /**
     * 更新岗位
     * 权限验证：只能更新自己创建的岗位
     * 
     * @param job 岗位对象（必须包含id字段）
     * @param currentUserId 当前用户ID
     * @return 更新后的岗位对象
     * @throws RuntimeException 如果岗位不存在或无权修改
     */
    Job updateJob(Job job, Long currentUserId, boolean isAdmin);
    
    /**
     * 删除岗位
     * 权限验证：只能删除自己创建的岗位
     * 
     * @param id 岗位ID
     * @param currentUserId 当前用户ID
     * @return true-删除成功
     * @throws RuntimeException 如果岗位不存在或无权删除
     */
    boolean deleteJob(Long id, Long currentUserId, boolean isAdmin);
    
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
    boolean updateJobStatus(Long id, Integer status, Long currentUserId, boolean isAdmin);
    
    /**
     * 根据公司ID获取岗位列表
     * 
     * @param companyId 公司用户ID
     * @return 岗位列表，按创建时间倒序排列
     */
    List<Job> getJobsByCompanyId(Long companyId);
}

