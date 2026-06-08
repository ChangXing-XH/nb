package com.example.recruitment.service;

import com.example.recruitment.entity.Resume;

/**
 * 简历服务接口
 * 提供简历相关的业务逻辑方法
 * 
 * @author system
 */
public interface ResumeService {
    
    /**
     * 获取学生的简历
     * 
     * @param studentId 学生用户ID
     * @return 简历对象，如果不存在则返回null
     */
    Resume getResumeByStudentId(Long studentId);
    
    /**
     * 保存或更新简历
     * 
     * @param resume 简历对象
     * @param studentId 学生用户ID
     * @return 保存后的简历对象
     */
    Resume saveOrUpdateResume(Resume resume, Long studentId);
    
    /**
     * 根据ID获取简历
     * 
     * @param id 简历ID
     * @return 简历对象
     */
    Resume getResumeById(Long id);
}









