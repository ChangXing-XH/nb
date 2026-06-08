package com.example.recruitment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.recruitment.entity.Resume;
import com.example.recruitment.mapper.ResumeMapper;
import com.example.recruitment.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 简历服务实现类
 * 实现简历相关的业务逻辑
 * 
 * @author system
 */
@Service
public class ResumeServiceImpl implements ResumeService {

    @Autowired
    private ResumeMapper resumeMapper;

    @Override
    public Resume getResumeByStudentId(Long studentId) {
        QueryWrapper<Resume> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);
        return resumeMapper.selectOne(queryWrapper);
    }

    @Override
    public Resume saveOrUpdateResume(Resume resume, Long studentId) {
        resume.setStudentId(studentId);
        
        Resume existingResume = getResumeByStudentId(studentId);
        if (existingResume != null) {
            // 更新
            resume.setId(existingResume.getId());
            resume.setUpdateTime(LocalDateTime.now());
            resumeMapper.updateById(resume);
            return resume;
        } else {
            // 新建
            resume.setCreateTime(LocalDateTime.now());
            resume.setUpdateTime(LocalDateTime.now());
            resumeMapper.insert(resume);
            return resume;
        }
    }

    @Override
    public Resume getResumeById(Long id) {
        return resumeMapper.selectById(id);
    }
}









